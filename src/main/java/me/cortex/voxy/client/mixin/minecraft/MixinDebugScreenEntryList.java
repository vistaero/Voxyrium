package me.cortex.voxy.client.mixin.minecraft;

import me.cortex.voxy.client.DebugEntries;
//? if MC_26_4
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//? endif
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
//? if MC_26_4
import net.minecraft.resources.ResourceKey;
//? else
import net.minecraft.resources.Identifier;
//? endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

@Mixin(DebugScreenEntryList.class)
public abstract class MixinDebugScreenEntryList {
//? if MC_26_4
    @Shadow @Final private List<ResourceKey<DebugScreenEntry>> currentlyEnabled;
//? else
    @Shadow @Final private List<Identifier> currentlyEnabled;
//? endif
    @Shadow public abstract boolean isOverlayVisible();

    @Final
    @Shadow
//? if MC_26_4
    private Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses;
//? else
    private Map<Identifier, DebugScreenEntryStatus> allStatuses;
//? endif

    @Inject(method = "rebuildCurrentList", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
    private void voxy$injectVersionDisplay(CallbackInfo cir) {
        if (this.isOverlayVisible()) {
//? if MC_26_4
            var id = DebugEntries.VERSION;
//? else
            var id = Identifier.fromNamespaceAndPath("voxy", "version");
//? endif
            if (!this.currentlyEnabled.contains(id)) {
                this.currentlyEnabled.add(id);
            }
        }

        DebugEntries.onRebuild(this.allStatuses, this.currentlyEnabled);
    }
}
