//? if MC_26_4
package me.cortex.voxy.client.iris;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuSampler;
import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.vk.VkBuffer;
import me.cortex.voxy.client.core.vk.VkCmd;
import me.cortex.voxy.client.core.vk.VkFrameCtx;
import me.cortex.voxy.client.core.vk.VkImage2D;
import me.cortex.voxy.client.core.vk.VkShaderPipeline;
import me.cortex.voxy.client.core.vk.VkShaderSource;
import me.cortex.voxy.client.core.vk.VkUploadStream;
import me.cortex.voxy.client.core.vk.render.VkFrameHost;
import me.cortex.voxy.client.core.vk.render.VkTerrainRenderer;
import me.cortex.voxy.client.core.vk.render.VkViewport;
import me.cortex.voxy.client.mixin.iris.IrisRenderingPipelineAccessor;
import me.cortex.voxy.common.Logger;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.backend.IrisImage;
import net.irisshaders.iris.gl.buffer.ShaderStorageBufferHolder;
import net.irisshaders.iris.gl.image.ImageHolder;
import net.irisshaders.iris.gl.texture.InternalTextureFormat;
import com.google.common.collect.ImmutableSet;
import java.util.function.Supplier;
import net.irisshaders.iris.gl.sampler.GlSampler;
import net.irisshaders.iris.gl.sampler.SamplerHolder;
import net.irisshaders.iris.gl.texture.TextureType;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.samplers.SamplerHeapLayout;
import net.irisshaders.iris.targets.WorldRenderTargets;
import net.irisshaders.iris.uniforms.custom.CustomUniforms;
import net.irisshaders.iris.vulkan.VulkanPackResources;
import net.minecraft.client.Minecraft;
import net.minecraft.data.AtlasIds;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkClearColorValue;
import org.lwjgl.vulkan.VkClearDepthStencilValue;
import org.lwjgl.vulkan.VkImageSubresourceRange;
import org.lwjgl.vulkan.VkRect2D;
import org.lwjgl.vulkan.VkRenderingAttachmentInfoKHR;
import org.lwjgl.vulkan.VkRenderingInfoKHR;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Pattern;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.vulkan.KHRDynamicRendering.vkCmdBeginRenderingKHR;
import static org.lwjgl.vulkan.KHRDynamicRendering.vkCmdEndRenderingKHR;
import static org.lwjgl.vulkan.VK10.*;

/** Owns the programs and depth exports for one Iris world pipeline. Uses the same
 * GPU-driven LOD geometry and viewport as the native renderer. */
public final class IrisVulkanPipeline implements AutoCloseable {
    public interface Access {
        IrisVulkanPipeline voxy$vulkanPipeline();
    }

    private static final int PACK_UNIFORM_BINDING = 11;
    private static final int PRE_TRANSLUCENT_DEPTH_BINDING = 12;
    private static final int PACK_SAMPLER_BASE = 16;
    private static final int PACK_BUFFER_BASE = 64;
    private static final Pattern COMPLEMENTARY_TRANSLUCENT_OUTPUT = Pattern.compile("\\bgbufferData0\\s*=\\s*color\\s*;");
    private static final int DEPTH_WRITERS = VK_PIPELINE_STAGE_EARLY_FRAGMENT_TESTS_BIT
            | VK_PIPELINE_STAGE_LATE_FRAGMENT_TESTS_BIT;
    private final IrisRenderingPipeline iris;
    private final IrisShaderPatch patch;
    private final CustomUniforms irisUniforms;
    private final ShaderStorageBufferHolder storage;
    private final IrisImage emptyDepth;
    private final DepthBinding opaqueDepthBinding = new DepthBinding(false);
    private final DepthBinding translucentDepthBinding = new DepthBinding(true);
    private IrisVoxyRenderPipelineData.StructLayout uniforms;
    private VkFrameCtx ctx;
    private VkBuffer uniformBuffer;
    private VkImage2D opaqueDepth, translucentDepth;
    private VkImage2D unshadowedDepth, unshadowedColor;
    private boolean opaqueAvailable, translucentAvailable;
    private boolean loggedOpaqueBinding, loggedTranslucentBinding;
    private VkShaderPipeline depthExport;
    private Program opaque, translucent;

    public IrisVulkanPipeline(IrisRenderingPipeline iris, IrisShaderPatch patch, CustomUniforms uniforms,
                              ShaderStorageBufferHolder storage) {
        this.iris = iris;
        this.patch = patch;
        this.irisUniforms = uniforms;
        this.storage = storage;
        this.emptyDepth = Iris.getRenderBackend().createImage("Voxy empty reverse-Z depth", TextureType.TEXTURE_2D,
                GpuFormat.R32_FLOAT, 1, 1, 1, true);
    }

    public void beginFrame() {
        this.opaqueAvailable = false;
        this.translucentAvailable = false;
    }

    public void addDepthSamplers(SamplerHolder samplers) {
        bindDepth(samplers, "vxDepthTexOpaque", this.opaqueDepthBinding);
        bindDepth(samplers, "vxDepthTexTrans", this.translucentDepthBinding);
    }

    private static void bindDepth(SamplerHolder samplers, String name, IrisImage image) {
        if (samplers.hasSampler(name)) {
            // Deferred passes can read opaque depth through vxDepthTexTrans before
            // translucency writes its own export. Capture the view at each draw.
            samplers.addDrawTextureSampler(new SamplerHolder.TextureBinding(name, null,
                    () -> GlSampler.NEAREST, null, () -> image), false, name);
        }
    }

    private final class DepthBinding implements IrisImage {
        private final boolean trans;

        private DepthBinding(boolean trans) { this.trans = trans; }
        private VkImage2D current() {
            return trans && translucentAvailable ? translucentDepth : opaqueAvailable ? opaqueDepth : null;
        }
        @Override public TextureType getType() { return TextureType.TEXTURE_2D; }
        @Override public int getWidth() { var image = current(); return image == null ? 1 : image.width; }
        @Override public int getHeight() { var image = current(); return image == null ? 1 : image.height; }
        @Override public int getDepth() { return 1; }
        @Override public long getView() {
            var image = current();
            if (image == null) return emptyDepth.getView();
            if (trans && translucentAvailable && !loggedTranslucentBinding) {
                loggedTranslucentBinding = true;
                Logger.info("Iris sampled Voxy vxDepthTexTrans (" + image.width + "x" + image.height + ", reverse-Z)");
            } else if (!trans && !loggedOpaqueBinding) {
                loggedOpaqueBinding = true;
                Logger.info("Iris sampled Voxy vxDepthTexOpaque (" + image.width + "x" + image.height + ", reverse-Z)");
            }
            return image.view;
        }
        @Override public void upload(ByteBuffer pixels) { throw new UnsupportedOperationException("Read-only Voxy depth"); }
        @Override public void clear() { throw new UnsupportedOperationException("Voxy owns the depth image"); }
        @Override public void close() {}
    }

    public void prepare(VkFrameCtx frame, VkUploadStream uploads, VkViewport view) {
        if (this.ctx != frame) {
            release();
            this.ctx = frame;
        }
        if (this.uniforms == null) {
            this.uniforms = IrisVoxyRenderPipelineData.uniformsFor(this.irisUniforms, this.patch);
        }
        if (this.uniforms != null) {
            if (this.uniformBuffer == null) this.uniformBuffer = new VkBuffer(frame, this.uniforms.size());
            this.irisUniforms.frameUniforms().stream().filter(uniform -> uniform.getName().startsWith("vx") && !uniform.getName().endsWith("Prev"))
                    .forEach(net.irisshaders.iris.uniforms.custom.cached.CachedUniform::update);
            this.uniforms.updater().accept(uploads.upload(this.uniformBuffer, 0, this.uniforms.size()));
            uploads.commit();
        }
        if (this.opaqueDepth == null || this.opaqueDepth.width != view.width || this.opaqueDepth.height != view.height) {
            if (this.opaqueDepth != null) this.opaqueDepth.free();
            if (this.translucentDepth != null) this.translucentDepth.free();
            this.opaqueDepth = makeDepth(view);
            this.translucentDepth = makeDepth(view);
        }
    }

    private VkImage2D makeDepth(VkViewport view) {
        return new VkImage2D(this.ctx, view.width, view.height, 1, VK_FORMAT_R32_SFLOAT,
                VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT | VK_IMAGE_USAGE_SAMPLED_BIT, VK_IMAGE_ASPECT_COLOR_BIT, false);
    }

    public void draw(VkTerrainRenderer terrain, VkViewport view, boolean trans, boolean temporal) {
        Program program = trans ? this.translucent : this.opaque;
        int[] targets = trans ? patch.getTranslucentTargets() : patch.getOpqaueTargets();
        var flipped = trans ? iris.getFlippedAfterTranslucent() : iris.getFlippedAfterPrepare();
        var renderTargets = ((IrisRenderingPipelineAccessor) iris).getRenderTargets();
        var views = new GpuTextureView[targets.length];
        for (int i = 0; i < targets.length; i++) {
            views[i] = renderTargets.getOrCreate(targets[i]).getTextureView(flipped.contains(targets[i]), false);
            var texture = views[i].texture();
            if (texture.getWidth(0) != view.width || texture.getHeight(0) != view.height) {
                throw new IllegalStateException("Voxy patch requires full-size Iris colortex" + targets[i]);
            }
        }
        int[] formats = Arrays.stream(views).mapToInt(VkFrameHost::vkFormat).toArray();
        if (program == null || !Arrays.equals(formats, program.formats)) {
            if (program != null) program.pipeline.free();
            program = compile(view, trans, targets, formats);
            if (trans) this.translucent = program; else this.opaque = program;
        }
        var compiled = program;
        boolean lodShadows = VoxyConfig.CONFIG.lodShadows;
        if (!lodShadows && this.unshadowedDepth == null && compiled.samplers.stream().anyMatch(Sample::usesShadowMap)) {
            this.unshadowedDepth = createUnshadowedTexture(true);
            this.unshadowedColor = createUnshadowedTexture(false);
        }
        long[] colorViews = Arrays.stream(views).mapToLong(VkFrameHost::vkView).toArray();
        // Iris uses GENERAL outside its render passes. Synchronize the external
        // attachments in both directions even though the layouts stay GENERAL.
        this.ctx.barrier(VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_ACCESS_MEMORY_WRITE_BIT | VK_ACCESS_MEMORY_READ_BIT,
                VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT | DEPTH_WRITERS | VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT,
                VK_ACCESS_COLOR_ATTACHMENT_READ_BIT | VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT
                        | VK_ACCESS_DEPTH_STENCIL_ATTACHMENT_READ_BIT | VK_ACCESS_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT
                        | VK_ACCESS_SHADER_READ_BIT);
        terrain.renderIris(view, colorViews, compiled.pipeline, binder -> {
            if (trans) {
                // Iris has copied the main depth after writing the solid first-person hand.
                binder.sampler(PRE_TRANSLUCENT_DEPTH_BINDING, VkFrameHost.vkView(renderTargets.getDepthTextureView(1)),
                        VkImage2D.createSampler(this.ctx.vk(), false, false), VkFrameHost.HOST_SAMPLED_LAYOUT);
            }
            bindPack(compiled, binder, colorViews, lodShadows);
        }, trans, temporal);
        this.ctx.barrier(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT,
                VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_ACCESS_MEMORY_READ_BIT | VK_ACCESS_MEMORY_WRITE_BIT);
    }

    private record Sample(int index, SamplerHeapLayout.Type type, SamplerHolder.TextureBinding texture) {
        boolean usesShadowMap() {
            return this.texture.key() instanceof String name
                    && (name.startsWith("shadowtex") || name.startsWith("shadowcolor"));
        }
    }
    private record Program(VkShaderPipeline pipeline, int[] formats, List<Sample> samplers, int[] storage) {}

    private Program compile(VkViewport view, boolean trans, int[] targets, int[] formats) {
        var used = new LinkedHashMap<String, SamplerHolder.TextureBinding>();
        var names = this.patch.getSamplerSet();
        var samplerCollector = new SamplerHolder() {
            @Override public boolean hasSampler(String name) { return names.containsKey(name); }
            @Override public boolean addTextureSampler(TextureBinding binding, boolean fallback, String... aliases) {
                boolean added = false;
                for (String name : aliases) {
                    if (hasSampler(name)) {
                        used.putIfAbsent(name, binding);
                        added = true;
                    }
                }
                return added;
            }
            @Override public void addExternalSampler(int textureUnit, String... aliases) {
                if (textureUnit == 0) {
                    var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
                    addTextureSampler(new TextureBinding("Voxy block atlas", () -> atlas.getTexture().textureView(),
                            () -> GlSampler.MIPPED_NEAREST_NEAREST, () -> atlas.getTexture().sampler()), false, aliases);
                } else if (Arrays.stream(aliases).anyMatch(this::hasSampler)) {
                    throw new IllegalArgumentException("Unsupported external Iris texture unit " + textureUnit);
                }
            }
        };
        var images = new ImageHolder() {
            @Override public boolean hasImage(String name) { return false; }
            @Override public void addTextureImage(java.util.function.Supplier<GpuTextureView> texture, InternalTextureFormat format, String name) {}
            @Override public void addImage(java.util.function.Supplier<IrisImage> image, InternalTextureFormat format, String name) {}
        };
        this.addDepthSamplers(samplerCollector);
        Supplier<ImmutableSet<Integer>> flipped = trans ? iris::getFlippedAfterTranslucent : iris::getFlippedAfterPrepare;
        this.iris.addGbufferOrShadowSamplers(samplerCollector, images, flipped,
                false, true, true, false, trans ? WorldRenderTargets.Phase.TRANSLUCENT : WorldRenderTargets.Phase.OPAQUE);

        var props = view.properties;
        var bindings = new ArrayList<>(List.of(VkShaderPipeline.ubo(0), VkShaderPipeline.ssbo(1),
                VkShaderPipeline.ssbo(3), VkShaderPipeline.ssbo(4), VkShaderPipeline.ssbo(5),
                VkShaderPipeline.sampler(8), VkShaderPipeline.sampler(9), VkShaderPipeline.sampler(10)));
        if (trans) bindings.add(VkShaderPipeline.sampler(PRE_TRANSLUCENT_DEPTH_BINDING));
        String uniformDeclaration = "";
        if (this.uniforms != null) {
            bindings.add(VkShaderPipeline.ubo(PACK_UNIFORM_BINDING));
            uniformDeclaration = "layout(std140, binding=" + PACK_UNIFORM_BINDING
                    + ") uniform VoxyIrisUniforms " + this.uniforms.layout() + ";\n";
        }
        var declarations = new StringBuilder(uniformDeclaration);
        var samplers = new ArrayList<Sample>();
        for (var entry : names.object2ObjectEntrySet()) {
            String name = entry.getKey();
            var supplier = used.get(name);
            if (supplier == null) throw new IllegalStateException("Iris has no Voxy sampler " + name);
            var type = Arrays.stream(SamplerHeapLayout.Type.values()).filter(t -> t.glsl.equals(entry.getValue()))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Unsupported Voxy sampler " + entry.getValue()));
            if (type.texelBuffer()) throw new IllegalArgumentException("Unexpected Voxy texture buffer " + name);
            int binding = PACK_SAMPLER_BASE + samplers.size();
            bindings.add(VkShaderPipeline.sampler(binding));
            samplers.add(new Sample(binding, type, supplier));
            declarations.append("layout(binding=").append(binding).append(") uniform ")
                    .append(entry.getValue()).append(' ').append(name).append(";\n");
        }
        var ssbos = this.patch.getSSBOs();
        int[] bufferIds = ssbos == null ? new int[0] : ssbos.keySet().toIntArray();
        for (int buffer : bufferIds) {
            int binding = PACK_BUFFER_BASE + buffer;
            bindings.add(VkShaderPipeline.ssbo(binding));
            declarations.append("layout(std430, binding=").append(binding).append(") buffer ")
                    .append(ssbos.get(buffer)).append("\n");
        }

        var desc = new VkShaderPipeline.GfxDesc();
        desc.name = trans ? "iris-lod-translucent" : "iris-lod-opaque";
        var light = Minecraft.getInstance().level.cardinalLighting();
        String taa = this.patch.getTAAShift();
        desc.vertGlsl = VkShaderSource.load("voxy:lod/gl46/quads3.vert", VkShaderSource.defs().props(props)
                .def("PATCHED_SHADER").defIf("TAA_PATCH", taa != null)
                .def("NO_SHADE_FACE_TINT", light.up()).def("UP_FACE_TINT", light.up())
                .def("DOWN_FACE_TINT", light.down()).def("Z_AXIS_FACE_TINT", light.north())
                .def("X_AXIS_FACE_TINT", light.east()).build());
        if (taa != null) desc.vertGlsl += "\n" + uniformDeclaration + "\nvec2 taaShift() " + taa + "\n";
        String source = VkShaderSource.load("voxy:lod/gl46/quads.frag", VkShaderSource.defs().props(props)
                .def("PATCHED_SHADER").def("PATCHED_SHADER_ALLOW_DERIVATIVES")
                .defIf("TRANSLUCENT", trans)
                .defIf("IRIS_POST_HAND", trans)
                .def("IRIS_PRE_TRANSLUCENT_DEPTH_BINDING", PRE_TRANSLUCENT_DEPTH_BINDING)
                .defIf("VOXY_VULKAN_SAMPLE_MASK_DISCARD", this.ctx.vk().needsSampleMaskDiscard).build());
        String fragment = trans ? applyComplementaryTranslucentFog(this.patch.getPatchTranslucentSource())
                : this.patch.getPatchOpaqueSource();
        desc.fragGlsl = source.replace("#version 460 core", "#version 460 core\n#extension GL_EXT_shader_non_constant_global_initializers : enable")
                + "\n" + declarations + "\n" + fragment;
        desc.colorFormats = formats;
        desc.depthFormat = view.depthStencil.format;
        desc.stencilFormat = view.depthStencil.format;
        desc.depthCompare = VkCmd.closerEqual(props);
        desc.stencilTestEqual1 = true;
        desc.bindings = bindings;
        desc.attachmentBlends = new ArrayList<>();
        for (int i = 0; i < targets.length; i++) {
            var blend = trans ? this.patch.blendForTarget(i) : null;
            desc.attachmentBlends.add(blend == null || blend.off() ? null
                    : new VkShaderPipeline.Blend(blendFactor(blend.sRGB()), blendFactor(blend.dRGB()),
                            blendFactor(blend.sA()), blendFactor(blend.dA())));
        }
        var compiled = new VkShaderPipeline(this.ctx, desc);
        Logger.info("Voxy compiled Iris Vulkan " + desc.name + " with targets " + Arrays.toString(targets)
                + ", " + samplers.size() + " sampled images");
        return new Program(compiled, formats, samplers, bufferIds);
    }

    private static String applyComplementaryTranslucentFog(String source) {
        // Reimagined r5.10.1 shades translucent LODs after the deferred fog pass.
        // Its LOD shader defines DoFog but omits the call used for near water.
        if (!"ComplementaryReimagined_r5.10.1.zip".equals(Iris.getCurrentPackName())) return source;
        int entry = source.indexOf("void voxy_emitFragment");
        if (entry < 0 || !source.substring(0, entry).contains("DoFog") || source.indexOf("DoFog", entry) >= 0) return source;

        var output = COMPLEMENTARY_TRANSLUCENT_OUTPUT.matcher(source).region(entry, source.length());
        if (!output.find()) return source;
        Logger.info("Applied fog to Complementary Reimagined translucent LODs");
        return source.substring(0, output.start()) + """
                float voxyFogSkyFade = 0.0;
                float voxyMaterialAlpha = color.a;
                color.a = 1.0;
                DoFog(color, voxyFogSkyFade, lViewPos, playerPos, VdotU, VdotS, dither, false, 0.0);
                color.a = voxyMaterialAlpha * (1.0 - voxyFogSkyFade);
                """ + source.substring(output.start());
    }

    private VkImage2D createUnshadowedTexture(boolean depth) {
        int aspect = depth ? VK_IMAGE_ASPECT_DEPTH_BIT : VK_IMAGE_ASPECT_COLOR_BIT;
        int format = depth ? VK_FORMAT_D32_SFLOAT : VK_FORMAT_R8G8B8A8_UNORM;
        var image = new VkImage2D(this.ctx, 1, 1, 1, format,
                VK_IMAGE_USAGE_TRANSFER_DST_BIT | VK_IMAGE_USAGE_SAMPLED_BIT, aspect, false);
        image.transition(VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL,
                VK_PIPELINE_STAGE_TOP_OF_PIPE_BIT, 0, VK_PIPELINE_STAGE_TRANSFER_BIT, VK_ACCESS_TRANSFER_WRITE_BIT);
        try (var stack = MemoryStack.stackPush()) {
            var range = VkImageSubresourceRange.calloc(1, stack).aspectMask(aspect).levelCount(1).layerCount(1);
            if (depth) {
                // Iris's shadow comparisons use forward depth (LESS_OR_EQUAL).
                var clear = VkClearDepthStencilValue.calloc(stack).depth(1.0f);
                vkCmdClearDepthStencilImage(this.ctx.cmd(), image.image, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, clear, range);
            } else {
                var clear = VkClearColorValue.calloc(stack).float32(0, 1).float32(1, 1).float32(2, 1).float32(3, 1);
                vkCmdClearColorImage(this.ctx.cmd(), image.image, VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL, clear, range);
            }
        }
        image.transition(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                VK_PIPELINE_STAGE_TRANSFER_BIT, VK_ACCESS_TRANSFER_WRITE_BIT,
                VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, VK_ACCESS_SHADER_READ_BIT);
        return image;
    }

    private void bindPack(Program program, VkShaderPipeline.Binder bindings, long[] outputViews, boolean lodShadows) {
        if (this.uniformBuffer != null) bindings.ubo(PACK_UNIFORM_BINDING, this.uniformBuffer);
        var heap = ((VulkanPackResources) this.iris.getPackSamplers().getResources()).getSamplerHeap();
        for (var sample : program.samplers) {
            if (!lodShadows && sample.usesShadowMap()) {
                var image = ((String) sample.texture.key()).startsWith("shadowtex") ? this.unshadowedDepth : this.unshadowedColor;
                var sampler = sample.type.glsl.endsWith("Shadow") ? GlSampler.NEAREST_HW : GlSampler.NEAREST;
                bindings.sampler(sample.index, image.view, heap.sampler(sampler.description()), VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL);
                continue;
            }
            var texture = sample.texture.resolve(sample.type);
            long view = texture.image() == null ? VkFrameHost.vkView(texture.texture()) : texture.image().getView();
            if (view == 0 || Arrays.stream(outputViews).anyMatch(output -> output == view)) {
                throw new IllegalStateException("Invalid sampled Iris image " + sample.texture.key());
            }
            long sampler = texture.nativeSampler() == null ? heap.sampler(texture.sampler())
                    : ((VulkanGpuSampler) texture.nativeSampler()).vkSampler();
            bindings.sampler(sample.index, view, sampler, VK_IMAGE_LAYOUT_GENERAL);
        }
        for (int id : program.storage) {
            var buffer = this.storage.getBuffer(id).buffer();
            bindings.ssbo(PACK_BUFFER_BASE + id, ((VulkanGpuBuffer) buffer).vkBuffer(), 0, buffer.size());
        }
    }

    public void exportDepth(VkViewport viewport, boolean trans) {
        if (this.depthExport == null) {
            var desc = new VkShaderPipeline.GfxDesc();
            desc.name = "voxy-iris-depth";
            desc.vertGlsl = VkShaderSource.load("voxy:post/fullscreen2.vert",
                    VkShaderSource.defs().props(viewport.properties).build());
            desc.fragGlsl = """
                    #version 460 core
                    layout(binding = 0) uniform sampler2D sourceDepth;
                    layout(location = 0) out float lodDepth;
                    void main() {
                        float depth = texelFetch(sourceDepth, ivec2(gl_FragCoord.xy), 0).r;
                        // Near depth is the stencil-seed value for vanilla-covered pixels.
                        lodDepth = depth == 1.0 ? 0.0 : depth;
                    }
                    """;
            desc.colorFormat = VK_FORMAT_R32_SFLOAT;
            desc.depthTest = false;
            desc.depthWrite = false;
            desc.topology = VK_PRIMITIVE_TOPOLOGY_TRIANGLE_STRIP;
            desc.bindings = List.of(VkShaderPipeline.sampler(0));
            this.depthExport = new VkShaderPipeline(this.ctx, desc);
        }
        var target = trans ? this.translucentDepth : this.opaqueDepth;
        var cmd = this.ctx.cmd();
        viewport.depthStencil.transition(VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                DEPTH_WRITERS, VK_ACCESS_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT,
                VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, VK_ACCESS_SHADER_READ_BIT);
        target.transition(VK_IMAGE_LAYOUT_GENERAL, VK_PIPELINE_STAGE_ALL_COMMANDS_BIT,
                VK_ACCESS_MEMORY_READ_BIT | VK_ACCESS_MEMORY_WRITE_BIT,
                VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT);
        try (var stack = MemoryStack.stackPush()) {
            var colors = VkRenderingAttachmentInfoKHR.calloc(1, stack).sType$Default()
                    .imageView(target.view).imageLayout(VK_IMAGE_LAYOUT_GENERAL)
                    .loadOp(VK_ATTACHMENT_LOAD_OP_DONT_CARE).storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            var rendering = VkRenderingInfoKHR.calloc(stack).sType$Default().layerCount(1).pColorAttachments(colors)
                    .renderArea(VkRect2D.calloc(stack).extent(e -> e.width(viewport.width).height(viewport.height)));
            vkCmdBeginRenderingKHR(cmd, rendering);
            this.depthExport.bind(cmd);
            VkCmd.setViewportScissor(cmd, viewport.width, viewport.height);
            try (var binder = this.depthExport.binder()) {
                binder.sampler(0, viewport.depthSampleView, VkImage2D.createSampler(this.ctx.vk(), false, false),
                        VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL).push(cmd);
            }
            vkCmdDraw(cmd, 4, 1, 0, 0);
            vkCmdEndRenderingKHR(cmd);
        }
        this.ctx.barrier(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT, VK_ACCESS_COLOR_ATTACHMENT_WRITE_BIT,
                VK_PIPELINE_STAGE_ALL_COMMANDS_BIT, VK_ACCESS_SHADER_READ_BIT);
        viewport.depthStencil.transition(VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL,
                VK_PIPELINE_STAGE_FRAGMENT_SHADER_BIT, VK_ACCESS_SHADER_READ_BIT,
                DEPTH_WRITERS, VK_ACCESS_DEPTH_STENCIL_ATTACHMENT_READ_BIT | VK_ACCESS_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT);
        if (trans) this.translucentAvailable = true; else this.opaqueAvailable = true;
    }

    private static int blendFactor(int value) {
        return switch (value) {
            case GL_ZERO -> VK_BLEND_FACTOR_ZERO;
            case GL_ONE -> VK_BLEND_FACTOR_ONE;
            case GL_SRC_COLOR -> VK_BLEND_FACTOR_SRC_COLOR;
            case GL_ONE_MINUS_SRC_COLOR -> VK_BLEND_FACTOR_ONE_MINUS_SRC_COLOR;
            case GL_SRC_ALPHA -> VK_BLEND_FACTOR_SRC_ALPHA;
            case GL_ONE_MINUS_SRC_ALPHA -> VK_BLEND_FACTOR_ONE_MINUS_SRC_ALPHA;
            case GL_DST_COLOR -> VK_BLEND_FACTOR_DST_COLOR;
            case GL_ONE_MINUS_DST_COLOR -> VK_BLEND_FACTOR_ONE_MINUS_DST_COLOR;
            case GL_DST_ALPHA -> VK_BLEND_FACTOR_DST_ALPHA;
            case GL_ONE_MINUS_DST_ALPHA -> VK_BLEND_FACTOR_ONE_MINUS_DST_ALPHA;
            case GL_SRC_ALPHA_SATURATE -> VK_BLEND_FACTOR_SRC_ALPHA_SATURATE;
            default -> throw new IllegalArgumentException("Unsupported Voxy Iris blend factor " + value);
        };
    }

    public void release() {
        beginFrame();
        if (this.opaque != null) { this.opaque.pipeline.free(); this.opaque = null; }
        if (this.translucent != null) { this.translucent.pipeline.free(); this.translucent = null; }
        if (this.uniformBuffer != null) { this.uniformBuffer.free(); this.uniformBuffer = null; }
        if (this.opaqueDepth != null) { this.opaqueDepth.free(); this.opaqueDepth = null; }
        if (this.translucentDepth != null) { this.translucentDepth.free(); this.translucentDepth = null; }
        if (this.unshadowedDepth != null) { this.unshadowedDepth.free(); this.unshadowedDepth = null; }
        if (this.unshadowedColor != null) { this.unshadowedColor.free(); this.unshadowedColor = null; }
        if (this.depthExport != null) { this.depthExport.free(); this.depthExport = null; }
        this.ctx = null;
    }

    @Override
    public void close() {
        release();
        this.emptyDepth.close();
    }
}
//? endif
