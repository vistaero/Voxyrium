package me.cortex.voxy.commonImpl.mixin.minecraft;

import me.cortex.voxy.commonImpl.IWorldGetIdentifier;
import me.cortex.voxy.commonImpl.WorldIdentifier;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class MixinWorld implements IWorldGetIdentifier {
//? if MC_26_4
    @Unique
    private ResourceKey<Level> voxy$key;
    @Unique
    private ResourceKey<DimensionType> voxy$dimension;
//? endif
    @Unique
    private WorldIdentifier identifier;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void voxy$injectIdentifier(WritableLevelData properties,
                                       ResourceKey<Level> key,
                                       RegistryAccess registryManager,
                                       Holder<DimensionType> dimensionEntry,
                                       boolean isClient,
//? if MC_26_4
//? else
                                       boolean debugWorld,
                                       long seed,
//? endif
                                       int maxChainedNeighborUpdates,
                                       CallbackInfo ci) {
//? if MC_26_4
        this.voxy$key = key;
        this.voxy$dimension = dimensionEntry == null?null:dimensionEntry.unwrapKey().orElse(null);
//? else
        if (key != null) {
            this.identifier = new WorldIdentifier(key, seed, dimensionEntry == null?null:dimensionEntry.unwrapKey().orElse(null));
        } else {
            this.identifier = null;
        }
//? endif
    }

    @Override
    public WorldIdentifier voxy$getIdentifier() {
//? if MC_26_4
        //Lazy since the seed is no longer passed to Level (26.4) and subclass fields are not set yet at <init> RETURN
        if (this.identifier == null && this.voxy$key != null) {
            this.identifier = new WorldIdentifier(this.voxy$key, WorldIdentifier.biomeSeedOf((Level)(Object)this), this.voxy$dimension);
        }
//? endif
        return this.identifier;
    }
}
