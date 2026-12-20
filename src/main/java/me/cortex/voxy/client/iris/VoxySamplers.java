package me.cortex.voxy.client.iris;

import net.irisshaders.iris.gl.sampler.GlSampler;
import net.irisshaders.iris.gl.sampler.SamplerHolder;
//? if MC_26_4
//? else
import net.irisshaders.iris.gl.texture.TextureType;
//? endif
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;

public class VoxySamplers {
    public static void addSamplers(IrisRenderingPipeline pipeline, SamplerHolder samplers) {
//? if MC_26_4
        if (me.cortex.voxy.client.core.vk.MinecraftVkHost.isMinecraftOnVulkan()) {
            var nativePipeline = ((IrisVulkanPipeline.Access) pipeline).voxy$vulkanPipeline();
            if (nativePipeline != null) nativePipeline.addDepthSamplers(samplers);
            return;
        }
//? endif
        var patchData = ((IGetVoxyPatchData)pipeline).voxy$getPatchData();
        if (patchData != null) {
            String[] opaqueNames = new String[]{"vxDepthTexOpaque"};
            String[] translucentNames = new String[]{"vxDepthTexTrans"};
            /*
            if (IrisShaderPatch.IMPERSONATE_DISTANT_HORIZONS) {
                opaqueNames = new String[]{"vxDepthTexOpaque", "dhDepthTex1"};
                translucentNames = new String[]{"vxDepthTexTrans", "dhDepthTex", "dhDepthTex0"};
            }*/

//? if MC_26_4
            var opaque = new IrisGlInterop.GlTextureImage(() -> {
//? else
            //TODO replace ()->0 with the actual depth texture id
            samplers.addDynamicSampler(TextureType.TEXTURE_2D, () -> {
//? endif
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
//? if MC_26_4
                if (pipeData == null || pipeData.thePipeline == null) {
//? else
                if (pipeData == null) {
//? endif
                    return 0;
                }
//? if MC_26_4
//? else
                if (pipeData.thePipeline == null) {
                    return 0;
                }

//? endif
                //In theory the first frame could be null
                var dt = pipeData.thePipeline.fb.getDepthTex();
//? if MC_26_4
                return dt == null ? 0 : dt.id;
            });
            var translucent = new IrisGlInterop.GlTextureImage(() -> {
//? else
                if (dt == null) {
                    return 0;
                }
                return dt.id;
            }, ()->GlSampler.MIPPED_NEAREST_NEAREST, opaqueNames);

            samplers.addDynamicSampler(TextureType.TEXTURE_2D, () -> {
//? endif
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
//? if MC_26_4
                if (pipeData == null || pipeData.thePipeline == null) {
//? else
                if (pipeData == null) {
                    return 0;
                }
                if (pipeData.thePipeline == null) {
//? endif
                    return 0;
                }
                //In theory the first frame could be null
                var dt = pipeData.thePipeline.fbTranslucent.getDepthTex();
//? if MC_26_4
                return dt == null ? 0 : dt.id;
            });

            samplers.addTextureSampler(new SamplerHolder.TextureBinding("voxy/depthTexOpaque", null, () -> GlSampler.MIPPED_NEAREST_NEAREST, null, () -> opaque), false, opaqueNames);
            samplers.addTextureSampler(new SamplerHolder.TextureBinding("voxy/depthTexTrans", null, () -> GlSampler.MIPPED_NEAREST_NEAREST, null, () -> translucent), false, translucentNames);
//? else
                if (dt == null) {
                    return 0;
                }
                return dt.id;
            }, ()->GlSampler.MIPPED_NEAREST_NEAREST, translucentNames);
//? endif
        }
    }
}
