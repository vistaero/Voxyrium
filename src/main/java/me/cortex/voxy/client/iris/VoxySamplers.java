package me.cortex.voxy.client.iris;

import net.irisshaders.iris.gl.sampler.GlSampler;
import net.irisshaders.iris.gl.sampler.SamplerHolder;
import net.irisshaders.iris.gl.texture.TextureType;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;

//? if MC_26_3
import me.cortex.voxy.client.core.vk.MinecraftVkHost;
//? endif

public class VoxySamplers {
    public static void addSamplers(IrisRenderingPipeline pipeline, SamplerHolder samplers) {
        //? if MC_26_3
        if (MinecraftVkHost.isMinecraftOnVulkan()) {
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

            //TODO replace ()->0 with the actual depth texture id
            //? if MC_26_3
            var opaque = new IrisGlInterop.GlTextureImage(() -> {
            //? else
            samplers.addDynamicSampler(TextureType.TEXTURE_2D, () -> {
            //? endif
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
                if (pipeData == null) {
                    return 0;
                }
                if (pipeData.thePipeline == null) {
                    return 0;
                }

                //In theory the first frame could be null
                var dt = pipeData.thePipeline.fb.getDepthTex();
                if (dt == null) {
                    return 0;
                }

                return dt.id;
            //? if MC_26_3
            });
            //? else
            }, ()->GlSampler.MIPPED_NEAREST_NEAREST, opaqueNames);
            //? endif

            //? if MC_26_3
            var translucent = new IrisGlInterop.GlTextureImage(() -> {
            //? else
            samplers.addDynamicSampler(TextureType.TEXTURE_2D, () -> {
            //? endif
                var pipeData = ((IGetIrisVoxyPipelineData)pipeline).voxy$getPipelineData();
                if (pipeData == null) {
                    return 0;
                }
                if (pipeData.thePipeline == null) {
                    return 0;
                }

                //In theory the first frame could be null
                var dt = pipeData.thePipeline.fbTranslucent.getDepthTex();
                if (dt == null) {
                    return 0;
                }

                return dt.id;
            //? if MC_26_3
            });

            samplers.addTextureSampler(new SamplerHolder.TextureBinding("voxy/depthTexOpaque", null, ()->GlSampler.MIPPED_NEAREST_NEAREST, null, ()->opaque), false, opaqueNames);
            samplers.addTextureSampler(new SamplerHolder.TextureBinding("voxy/depthTexTrans", null, ()->GlSampler.MIPPED_NEAREST_NEAREST, null, ()->translucent), false, translucentNames);
            //? else
            }, ()->GlSampler.MIPPED_NEAREST_NEAREST, translucentNames);
            //? endif
        }
    }
}
