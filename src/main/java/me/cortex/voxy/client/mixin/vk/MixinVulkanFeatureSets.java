//? if MC_26_4
package me.cortex.voxy.client.mixin.vk;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.backend.vulkan.VulkanFeatureSets;
import com.mojang.renderpearl.backend.vulkan.init.FeatureSet;
import com.mojang.renderpearl.backend.vulkan.init.VulkanFeature;
import com.mojang.renderpearl.backend.vulkan.init.VulkanPNextStruct;
import org.lwjgl.vulkan.VkPhysicalDeviceDynamicRenderingFeaturesKHR;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashSet;
import java.util.Set;

import static org.lwjgl.vulkan.KHRDynamicRendering.VK_KHR_DYNAMIC_RENDERING_EXTENSION_NAME;
import static org.lwjgl.vulkan.KHRPushDescriptor.VK_KHR_PUSH_DESCRIPTOR_EXTENSION_NAME;

@Mixin(VulkanFeatureSets.class)
public class MixinVulkanFeatureSets {
    @ModifyReturnValue(method = "optionalFeatureSets", at = @At("RETURN"))
    private static Set<FeatureSet> voxy$requestNativeFeatures(Set<FeatureSet> vanilla) {
        var requested = new HashSet<>(vanilla);
        var dynamicRendering = new VulkanFeature(
                new VulkanPNextStruct(VkPhysicalDeviceDynamicRenderingFeaturesKHR.class), "dynamicRendering");
        requested.add(new FeatureSet("Voxy native Vulkan",
                Set.of(VK_KHR_DYNAMIC_RENDERING_EXTENSION_NAME, VK_KHR_PUSH_DESCRIPTOR_EXTENSION_NAME),
                Set.of(dynamicRendering)));
        requested.add(new FeatureSet("Voxy indirect draw count", Set.of(),
                Set.of(new VulkanFeature(VulkanFeatureSets.VK12_FEATURES_STRUCT, "drawIndirectCount"))));
        return requested;
    }
}
//? endif
