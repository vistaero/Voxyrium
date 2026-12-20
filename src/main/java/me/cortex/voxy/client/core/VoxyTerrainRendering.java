//? if MC_26_3
package me.cortex.voxy.client.core;

import me.cortex.voxy.client.core.backend.VoxyGraphicsBackend;
import me.cortex.voxy.client.core.backend.blaze3d.VoxyBlaze3DProbeRenderer;
import me.cortex.voxy.client.core.util.IrisUtil;
import me.cortex.voxy.client.core.vk.MinecraftVkHost;
import me.cortex.voxy.client.core.vk.MinecraftVkHostAdapter;
//? if MC_26_4
import me.cortex.voxy.client.iris.IrisVulkanPipeline;
//? endif
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.GameRendererStorage;
import net.minecraft.client.Minecraft;

/** Render-thread context retained until Minecraft closes its terrain pass in 26.3. */
public final class VoxyTerrainRendering {
    private static ChunkRenderMatrices matrices;
    private static CameraTransform camera;
    private static boolean opaqueRendered;

    public static void capture(ChunkRenderMatrices matrices, double x, double y, double z) {
        if (IrisUtil.irisShadowActive()) return;
        VoxyTerrainRendering.matrices = matrices;
        camera = new CameraTransform(x, y, z);
        opaqueRendered = false;
    }

    public static boolean needsSeparateTerrainPass() {
//? if MC_26_4
        if (VoxyGraphicsBackend.usesNativeVulkanRenderer() && IrisUtil.irisShaderpackActiveSafe()) return false;
//? endif
        return matrices != null && !IrisUtil.irisShadowActive()
                && (VoxyGraphicsBackend.usesBlaze3dRenderer() || VoxyGraphicsBackend.usesNativeVulkanRenderer());
    }

    public static void renderOpaque() {
//? if MC_26_4
        if (VoxyGraphicsBackend.usesNativeVulkanRenderer() && IrisUtil.irisShaderpackActiveSafe()) return;
//? endif
        if (matrices == null || opaqueRendered || IrisUtil.irisShadowActive()) return;
        opaqueRendered = true;
        var gameRenderer = Minecraft.getInstance().gameRenderer;
        var target = gameRenderer.mainRenderTarget();
        if (VoxyGraphicsBackend.usesBlaze3dRenderer()) {
            VoxyBlaze3DProbeRenderer.renderOpaque(matrices, target.getColorTextureView(),
                    target.getDepthTextureView(), camera, ((GameRendererStorage) gameRenderer).sodium$getFogParameters());
        } else if (VoxyGraphicsBackend.usesNativeVulkanRenderer()
                && MinecraftVkHost.get() instanceof MinecraftVkHostAdapter adapter) {
            var renderer = IVoxyRenderSystemHolder.getNullable();
            if (renderer != null && renderer.vkCore != null) {
                renderer.vkCore.renderFrame(target, adapter, matrices, camera.x, camera.y, camera.z);
            }
        }
    }

    public static void renderTranslucent() {
        try {
            if (matrices == null || !VoxyGraphicsBackend.usesBlaze3dRenderer() || IrisUtil.irisShadowActive()) return;
            var gameRenderer = Minecraft.getInstance().gameRenderer;
            var target = gameRenderer.mainRenderTarget();
            var fog = ((GameRendererStorage) gameRenderer).sodium$getFogParameters();
            VoxyBlaze3DProbeRenderer.renderWater(matrices, target.getColorTextureView(), target.getDepthTextureView(), camera, fog);
        } finally {
            matrices = null;
            camera = null;
            opaqueRendered = false;
        }
    }

//? if MC_26_4
    public static void renderIris(IrisVulkanPipeline iris, boolean translucent) {
        if (!VoxyGraphicsBackend.usesNativeVulkanRenderer() || IrisUtil.irisShadowActive()
                || !(MinecraftVkHost.get() instanceof MinecraftVkHostAdapter adapter)) return;
        var renderer = IVoxyRenderSystemHolder.getNullable();
        if (renderer == null || renderer.vkCore == null) return;
        if (translucent) {
            renderer.vkCore.renderIrisTranslucent(adapter, iris);
        } else if (matrices != null && !opaqueRendered) {
            opaqueRendered = true;
            var target = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            renderer.vkCore.renderFrame(target, adapter, matrices, camera.x, camera.y, camera.z, iris);
        }
    }
//? endif

    private VoxyTerrainRendering() {}
}
//? endif
