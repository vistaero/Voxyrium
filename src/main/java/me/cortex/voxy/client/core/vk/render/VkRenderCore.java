package me.cortex.voxy.client.core.vk.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
//? if MC_26_4
import me.cortex.voxy.client.iris.IrisVulkanPipeline;
//? endif
import me.cortex.voxy.client.config.VoxyConfig;
import me.cortex.voxy.client.core.RenderProperties;
import me.cortex.voxy.client.core.VoxyRenderSystem;
import me.cortex.voxy.client.core.model.ModelBakerySubsystem;
import me.cortex.voxy.client.core.rendering.RenderDistanceTracker;
import me.cortex.voxy.client.core.rendering.ViewportSelector;
import me.cortex.voxy.client.core.rendering.building.RenderGenerationService;
import me.cortex.voxy.client.core.model.bakery.IAtlasTextureReader;
import me.cortex.voxy.client.core.rendering.bounding.StreamedBoundStore;
import me.cortex.voxy.client.core.rendering.hierachical.AsyncNodeManager;
import me.cortex.voxy.client.core.rendering.util.AbstractDownloadStream;
import me.cortex.voxy.client.core.rendering.util.AbstractUploadStream;
import me.cortex.voxy.client.core.vk.MinecraftVkHost;
import me.cortex.voxy.client.core.vk.MinecraftVkHostAdapter;
import me.cortex.voxy.client.core.vk.VkAtlasTextureReader;
import me.cortex.voxy.client.core.vk.VkBuffer;
import me.cortex.voxy.client.core.vk.VkDownloadStream;
import me.cortex.voxy.client.core.vk.VkFrameCtx;
import me.cortex.voxy.client.core.vk.VkUploadStream;
import me.cortex.voxy.client.core.vk.VulkanBackend;
import me.cortex.voxy.common.Logger;
import me.cortex.voxy.common.thread.ServiceManager;
import me.cortex.voxy.common.world.WorldEngine;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.Minecraft;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayDeque;
import java.util.Deque;

//The pure-Vulkan render core: constructed instead of the GL pipeline when MC
// itself runs on Vulkan. Owns every GPU-facing subsystem (streams, geometry,
// models, traversal, terrain renderer, compositor) on MC's adopted device, and
// shares the CPU-side services (node manager, mesh generation, model bakery,
// render-distance tracking) with the GL path.
//
//Everything records into MC's frame command buffer from the render hook
// (MixinSodiumOpaqueVkFrame, TAIL of Sodium's opaque terrain draw), between
// MC's opaque terrain pass and the rest of its frame. No OpenGL is touched.
public class VkRenderCore {
    private final WorldEngine worldIn;
    private final VkFrameCtx frameCtx;
    private final VkUploadStream uploadStream;
    private final VkDownloadStream downloadStream;

    private final RenderProperties properties;
    private final VkModelStore modelStore;
    private final ModelBakerySubsystem modelService;
    private final RenderGenerationService renderGen;
    private final VkSectionGeometryData geometryData;
    private final AsyncNodeManager nodeManager;
    private final VkNodeCleaner nodeCleaner;
    private final VkTraversal traversal;
    private final VkTerrainRenderer terrainRenderer;
    private final VkCompositor compositor;
    private final VkSSAO ssao;
    private final VkBoundRenderer boundRenderer;
    private final StreamedBoundStore visibleSectionStream;
    private boolean shutDown = false;
//? if MC_26_4
    private IrisVulkanPipeline irisPipeline;
    private VkViewport irisViewport;
//? endif
    private final RenderDistanceTracker renderDistanceTracker;
    private final ViewportSelector<VkViewport> viewportSelector;

    public VkRenderCore(WorldEngine world, ServiceManager sm) {
        world.acquireRef();
        Logger.info("Creating Voxy pure-Vulkan render core");
        Deque<Runnable> cpuRollback = new ArrayDeque<>();
        Deque<Runnable> gpuRollback = new ArrayDeque<>();
        VkFrameCtx initializationContext = null;
        boolean callbacksInstalled = false;
        try {
            this.worldIn = world;
            var host = MinecraftVkHost.get();
            if (host == null) throw new IllegalStateException("No Minecraft Vulkan host adapter registered");
            var vctx = VulkanBackend.context();//adopts MC's device
            this.frameCtx = new VkFrameCtx(vctx);
            initializationContext = this.frameCtx;
            gpuRollback.addFirst(this.frameCtx::free);

            //Install the VK streams BEFORE any shared class touches the singletons
            this.uploadStream = new VkUploadStream(this.frameCtx, 1 << 26);//64 mb, same as GL
            gpuRollback.addFirst(this.uploadStream::free);
            this.downloadStream = new VkDownloadStream(this.frameCtx, 1 << 25);//32 mb, same as GL
            gpuRollback.addFirst(this.downloadStream::free);
            AbstractUploadStream.setInstance(this.uploadStream);
            AbstractDownloadStream.setInstance(this.downloadStream);

            this.properties = RenderProperties.getRenderProperties();

            //Install the VK atlas readback BEFORE the model bakery reads the block atlas
            // (its constructor does a synchronous GPU->CPU copy)
            IAtlasTextureReader.setInstance(
                    new VkAtlasTextureReader(this.frameCtx));

            this.modelStore = new VkModelStore(this.frameCtx, this.uploadStream);
            Runnable releaseModelStore = this.modelStore::free;
            gpuRollback.addFirst(releaseModelStore);
            this.modelService = new ModelBakerySubsystem(world.getMapper(), this.modelStore);
//? if MC_26_4
            if (me.cortex.voxy.client.core.util.IrisUtil.IRIS_INSTALLED) {
                this.modelService.factory.setCustomBlockStateMapping(
                        net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings.INSTANCE.getBlockStateIds());
            }
//? endif
            //Ownership transfers to the bakery after its constructor succeeds.
            gpuRollback.remove(releaseModelStore);
            gpuRollback.addFirst(this.modelService::shutdown);
            this.renderGen = new RenderGenerationService(world, this.modelService, sm, false);
            cpuRollback.addFirst(this.renderGen::shutdown);

            this.geometryData = new VkSectionGeometryData(this.frameCtx, 1 << 20, geometryCapacity());
            gpuRollback.addFirst(this.geometryData::free);
            var nodeGpuOps = new VkNodeGpuOps(this.frameCtx, this.uploadStream);
            Runnable releaseNodeOps = nodeGpuOps::free;
            gpuRollback.addFirst(releaseNodeOps);
            this.nodeManager = new AsyncNodeManager(1 << 21, this.geometryData, this.renderGen,
                    nodeGpuOps);
            gpuRollback.remove(releaseNodeOps);
            cpuRollback.addFirst(this.nodeManager::stop);
            this.nodeCleaner = new VkNodeCleaner(this.frameCtx, this.uploadStream, this.downloadStream, this.nodeManager);
            gpuRollback.addFirst(this.nodeCleaner::free);
            this.traversal = new VkTraversal(this.frameCtx, this.uploadStream, this.downloadStream,
                    this.properties, this.nodeManager, this.nodeCleaner, this.renderGen);
            gpuRollback.addFirst(this.traversal::free);
            this.terrainRenderer = new VkTerrainRenderer(this.frameCtx, this.uploadStream, this.downloadStream,
                    this.properties, this.geometryData, this.modelStore);
            gpuRollback.addFirst(this.terrainRenderer::free);
            this.compositor = new VkCompositor(this.frameCtx, this.uploadStream, this.properties,
                    VoxyConfig.CONFIG.getFogMode().hasFog);
            gpuRollback.addFirst(this.compositor::free);
            this.ssao = new VkSSAO(this.frameCtx, this.uploadStream, this.properties, VoxyConfig.CONFIG.getSSAOMode());
            gpuRollback.addFirst(this.ssao::free);
            //Depth-bound culling: Sodium's visibility mixins feed the store; the bound
            // renderer rasters visible-chunk AABBs into the depth-bound image so the
            // terrain shaders can discard LOD fragments vanilla terrain will cover.
            this.visibleSectionStream = new StreamedBoundStore(
                    size -> new VkBuffer(this.frameCtx, size));
            gpuRollback.addFirst(this.visibleSectionStream::free);
            this.boundRenderer = new VkBoundRenderer(this.frameCtx, this.uploadStream, this.properties);
            gpuRollback.addFirst(this.boundRenderer::free);

            callbacksInstalled = true;
            world.setDirtyCallback(this.nodeManager::worldEvent);
            Arrays.stream(world.getMapper().getBiomeEntries()).forEach(this.modelService::addBiome);
            world.getMapper().setBiomeCallback(this.modelService::addBiome);
            this.nodeManager.start();

            this.viewportSelector = new ViewportSelector<>(() ->
                    new VkViewport(this.frameCtx, this.properties, this.geometryData.getMaxSectionCount()));
            gpuRollback.addFirst(this.viewportSelector::free);

            int minSec = Minecraft.getInstance().level.getMinSectionY() >> 5;
            int maxSec = (Minecraft.getInstance().level.getMaxSectionY() - 1) >> 5;
            this.renderDistanceTracker = new RenderDistanceTracker(40, minSec, maxSec,
                    this.nodeManager::addTopLevel, this.nodeManager::removeTopLevel);
            this.setRenderDistance(VoxyConfig.CONFIG.sectionRenderDistance);

            this.frameCtx.flushImmediate();
            Logger.info("Voxy pure-Vulkan render core created with " + this.geometryData.getMaxCapacity() + " geometry capacity");
        } catch (RuntimeException | Error e) {
            if (callbacksInstalled) {
                world.setDirtyCallback(null);
                world.getMapper().setBiomeCallback(null);
                world.getMapper().setStateCallback(null);
            }
            //Some stop methods also free GPU objects. Complete initialization
            //commands first, then stop producers before destroying consumers.
            if (initializationContext != null) {
                try { initializationContext.waitIdleRetireAll(); }
                catch (RuntimeException | Error cleanupFailure) { e.addSuppressed(cleanupFailure); }
            }
            rollback(cpuRollback, e);
            rollback(gpuRollback, e);
            AbstractUploadStream.clearInstance();
            AbstractDownloadStream.clearInstance();
            IAtlasTextureReader.clearInstance();
            world.releaseRef();
            throw e;
        }
    }

    private static void rollback(Deque<Runnable> actions, Throwable failure) {
        while (!actions.isEmpty()) {
            try { actions.removeFirst().run(); }
            catch (RuntimeException | Error cleanupFailure) { failure.addSuppressed(cleanupFailure); }
        }
    }

    private static long geometryCapacity() {
        //Conservative fixed allocation (no sparse residency tricks on VK): 2GB, halved on failure inside VkSectionGeometryData
        return 2048L << 20;
    }

    //Renders one Voxy frame into MC's frame command buffer. Called from the
    // render hook right after MC's opaque terrain pass, on the render thread.
    //
    //matrices are Sodium's per-frame ChunkRenderMatrices — the exact
    // projection+modelView MC/Sodium just drew the terrain with, INCLUDING
    // per-frame view bobbing/nausea/portal warps. They must be used instead of
    // the raw cameraRenderState matrices: computeProjectionMat extracts the
    // bob delta as rawMCProj^-1 x base, which collapses to identity if base IS
    // rawMCProj, and viewRotationMatrix is rotation-only — both of which made
    // the LODs bounce relative to vanilla terrain while walking.
    public void renderFrame(RenderTarget target, MinecraftVkHostAdapter adapter, ChunkRenderMatrices matrices,
                            double camX, double camY, double camZ) {
//? if MC_26_4
        renderFrame(target, adapter, matrices, camX, camY, camZ, null);
    }

    public void prepareIrisUniformViewport() {
        var client = Minecraft.getInstance();
        var state = client.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        if (state == null || !state.initialized) return;
        var target = client.gameRenderer.mainRenderTarget();
        var view = this.viewportSelector.getViewport();
        view.setVanillaProjection(state.projectionMatrix)
                .setProjection(VoxyRenderSystem.computeProjectionMat(this.properties, state.projectionMatrix),
                        VoxyRenderSystem.getNearPlane(), 16 * 3000)
                .setModelView(state.viewRotationMatrix)
                .setCamera(state.pos.x, state.pos.y, state.pos.z)
                .setScreenSize(target.width, target.height)
                .update();
        this.irisViewport = view;
    }

    public VkViewport irisViewport() {
        return this.irisViewport;
    }

    public void renderIrisTranslucent(MinecraftVkHostAdapter adapter, IrisVulkanPipeline iris) {
        if (this.irisPipeline != iris || this.irisViewport == null) return;
        var cmd = adapter.frameCommandBuffer();
        if (cmd == null) throw new IllegalStateException("No Vulkan command buffer for Iris translucency");
        this.frameCtx.beginFrame(cmd);
        try {
            iris.draw(this.terrainRenderer, this.irisViewport, true, false);
            iris.exportDepth(this.irisViewport, true);
        } finally {
            this.frameCtx.endFrame();
            this.frameCtx.pollRetired();
        }
    }

    public void renderFrame(RenderTarget target, MinecraftVkHostAdapter adapter, ChunkRenderMatrices matrices,
                            double camX, double camY, double camZ, IrisVulkanPipeline iris) {
        this.irisViewport = null;
        if (this.irisPipeline != iris && this.irisPipeline != null) this.irisPipeline.release();
        this.irisPipeline = iris;
//? endif
        var frameCmd = adapter.frameCommandBuffer();
        if (frameCmd == null) {
            Logger.warn("Voxy VK: no frame command buffer at hook point, skipping frame");
            return;
        }
        var crs = Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        if (crs == null || !crs.initialized) return;

        this.frameCtx.flushImmediate();
        this.frameCtx.beginFrame(frameCmd);
        try {
            if (me.cortex.voxy.commonImpl.VoxyCommon.IS_MINE_IN_ABYSS) {//same camera trickery as the GL setupViewport
                int sector = (((int) Math.floor(camX) >> 4) + 512) >> 10;
                camX -= sector << 14;//10+4
                camY += (16 + (256 - 32 - sector * 30)) * 16;
            }

            var viewport = this.viewportSelector.getViewport();
            var voxyProjection = VoxyRenderSystem.computeProjectionMat(this.properties, matrices.projection());
            var fog = crs.fogData == null ? null : new FogParameters(
                    crs.fogData.color.x, crs.fogData.color.y, crs.fogData.color.z, crs.fogData.color.w,
                    crs.fogData.environmentalStart, crs.fogData.environmentalEnd,
                    crs.fogData.renderDistanceStart, crs.fogData.renderDistanceEnd);
            viewport.setVanillaProjection(matrices.projection())
                    .setProjection(voxyProjection, VoxyRenderSystem.getNearPlane(), 16 * 3000)
                    .setModelView(matrices.modelView())//setModelView copies into the viewport's own matrix
                    .setCamera(camX, camY, camZ)
                    .setScreenSize(target.width, target.height)
                    .setFogParameters(fog)
                    .update();
            viewport.frameId++;
            if (viewport.width <= 0 || viewport.height <= 0) return;
            viewport.ensureTargets();

            var rt = new VkCompositor.VkViewportRT(viewport,
                    target.getColorTextureView(), target.getDepthTextureView(), target.width, target.height);

            //1. copy MC depth in + stencil mask (also clears the offscreen targets)
            this.compositor.setupDepthStencil(rt);

            //1.5 raster the vanilla-visible chunk bounds into the depth-bound image
            // (sampled by the terrain draws below to cull LOD fragments behind vanilla)
            this.boundRenderer.render(viewport, this.visibleSectionStream);

            //2. opaque LOD terrain (draw calls generated LAST frame)
//? if MC_26_4
            if (iris != null) {
                this.irisViewport = viewport;
                iris.prepare(this.frameCtx, this.uploadStream, viewport);
                iris.draw(this.terrainRenderer, viewport, false, false);
            } else
//? endif
            this.terrainRenderer.renderOpaque(viewport, false);

            //3. HiZ + node management + hierarchical traversal
            this.compositor.offscreenToSampled(viewport);
            viewport.hiZ.buildMipChain(viewport.depthSampleView, viewport.width, viewport.height);
            this.compositor.offscreenToAttachment(viewport);

            this.downloadStream.tick();
            this.nodeManager.tick(this.traversal.getNodeBuffer(), this.nodeCleaner);
            this.nodeCleaner.tick(this.traversal.getNodeBuffer());
            this.traversal.doTraversal(viewport);

            //4. build the draw commands for this frame (prep, raster cull, cmdgen, translucency sort)
            this.terrainRenderer.buildDrawCalls(viewport);

            //5. temporal, then SSAO (reads colour+depth, writes colourSSAO with
            // sanitized alpha), then translucents onto the SSAO output — the same
            // opaque->temporal->SSAO->translucent order as the GL pipeline
//? if MC_26_4
            if (iris != null) {
                iris.draw(this.terrainRenderer, viewport, false, true);
                iris.exportDepth(viewport, false);
            } else {
 //? endif
            this.terrainRenderer.renderTemporal(viewport);
            this.ssao.compute(viewport, rt);
            this.terrainRenderer.renderTranslucent(viewport);

            //6. composite into MC's frame
            this.compositor.offscreenToSampled(viewport);
            this.compositor.composite(rt);
//? if MC_26_4
            }
//? endif

            //7. dynamic CPU work (uploads recycled, model baking, render distance tracking)
            this.uploadStream.tick();
            this.renderDistanceTracker.setCenterAndProcess(viewport.cameraX, viewport.cameraZ);
            this.modelService.tick(900_000);
        } finally {
            this.frameCtx.endFrame();
            this.frameCtx.pollRetired();
        }
    }

    public void setRenderDistance(float renderDistance) {
        this.renderDistanceTracker.setRenderDistance((int) Math.ceil(renderDistance + 1));
    }

    public void addDebugInfo(List<String> debug) {
        debug.add("VK host mode: " + VulkanBackend.statusLine());
        debug.add("VkBuf [#/Mb]: [" + VkBuffer.getCount() + "/"
                + (VkBuffer.getTotalSize() / 1_000_000) + "]");
        this.modelService.addDebugData(debug);
        this.renderGen.addDebugData(debug);
        this.nodeManager.addDebug(debug);
        this.ssao.addDebugInfo(debug);
    }

    public void shutdown() {
        if (this.shutDown) {
            //Idempotent: a second teardown would double-free / re-idle the device
            return;
        }
        this.shutDown = true;
        Logger.info("Shutting down Voxy pure-Vulkan render core");

        //CPU-only stop first: detach world callbacks and join the node/gen worker
        // threads (both produce CPU data only — GPU upload happens on the render
        // thread), so nothing can enqueue more work while we tear down. The model
        // bakery is NOT stopped here — its shutdown() frees GPU resources
        // (VkModelStore), so it must run AFTER the device is idle.
        try {
            this.worldIn.setDirtyCallback(null);
            this.worldIn.getMapper().setBiomeCallback(null);
            this.worldIn.getMapper().setStateCallback(null);
            this.nodeManager.stop();
            this.renderGen.shutdown();
        } catch (Exception e) {
            Logger.error("Error stopping VK render core CPU services", e);
        }

        //Only touch the GPU if MC's adopted device is still alive. On full game
        // exit MC's VulkanDevice.close() (which clears the host) can run before
        // the level renderer closes; issuing vkDeviceWaitIdle / vkDestroy*
        // against a destroyed device is a use-after-free in the driver. If the
        // host is already gone the objects are unreachable anyway, so leaking
        // them is strictly safer than a native crash.
        boolean deviceAlive = MinecraftVkHost.get() != null;
        if (deviceAlive) {
//? if MC_26_4
            if (this.irisPipeline != null) this.irisPipeline.release();
//? endif
            try {
                //Idle the device BEFORE destroying anything, so no destroy races
                // GPU work still referencing these objects
                //Discard readback callbacks as their CPU recipients are stopped.
                //This also drains the current frame before any source is freed.
                this.downloadStream.waitDiscard();
                //modelService.shutdown() joins the (CPU) baking thread and frees
                // the VkModelStore exactly once. It OWNS the store's lifetime —
                // VkRenderCore must not free modelStore itself (double
                // vkDestroySampler, observed NVIDIA SIGSEGV on world unload).
                cleanupComponent("model service", this.modelService::shutdown);
                cleanupComponent("bound renderer", this.boundRenderer::free);
                cleanupComponent("visible section stream", this.visibleSectionStream::free);
                cleanupComponent("traversal", this.traversal::free);
                cleanupComponent("node cleaner", this.nodeCleaner::free);
                cleanupComponent("geometry data", this.geometryData::free);
                cleanupComponent("terrain renderer", this.terrainRenderer::free);
                cleanupComponent("SSAO", this.ssao::free);
                cleanupComponent("compositor", this.compositor::free);
                cleanupComponent("viewport selector", this.viewportSelector::free);
                cleanupComponent("upload stream", this.uploadStream::free);
                cleanupComponent("download stream", this.downloadStream::free);
                cleanupComponent("frame context", this.frameCtx::free);
            } catch (Exception e) {
                Logger.error("Error shutting down VK render core GPU resources", e);
            }
        } else {
            Logger.warn("Voxy VK: Minecraft's Vulkan device is already gone at shutdown; "
                    + "skipping GPU teardown to avoid destroying objects on a dead device");
        }

        AbstractUploadStream.clearInstance();
        AbstractDownloadStream.clearInstance();
        IAtlasTextureReader.clearInstance();

        this.worldIn.releaseRef();
        Logger.info("VK render core shutdown completed");
    }

    public StreamedBoundStore getVisibleSectionStream() {
        return this.visibleSectionStream;
    }

    private static void cleanupComponent(String name, Runnable cleanup) {
        try {
            cleanup.run();
        } catch (Exception e) {
            Logger.error("Error shutting down VK render core component: " + name, e);
        }
    }

    public WorldEngine getEngine() {
        return this.worldIn;
    }
}
