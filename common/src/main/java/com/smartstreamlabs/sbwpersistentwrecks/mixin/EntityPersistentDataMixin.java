package com.smartstreamlabs.sbwpersistentwrecks.mixin;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPersistentDataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reproduces NeoForge Entity#getPersistentData() storage and ForgeData save/load key.
 */
@Mixin(Entity.class)
public abstract class EntityPersistentDataMixin implements SbwpwPersistentDataHolder {
    @Unique
    private static final String SBWPW_FORGE_DATA_KEY = "ForgeData";

    @Unique
    private CompoundTag sbwpw$persistentData;

    @Override
    public CompoundTag sbwpw$getPersistentData() {
        if (this.sbwpw$persistentData == null) {
            this.sbwpw$persistentData = new CompoundTag();
        }
        return this.sbwpw$persistentData;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void sbwpw$writePersistentData(CompoundTag compound, CallbackInfoReturnable<CompoundTag> cir) {
        if (this.sbwpw$persistentData != null && !this.sbwpw$persistentData.isEmpty()) {
            compound.put(SBWPW_FORGE_DATA_KEY, this.sbwpw$persistentData.copy());
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void sbwpw$readPersistentData(CompoundTag compound, CallbackInfo ci) {
        if (compound.contains(SBWPW_FORGE_DATA_KEY, CompoundTag.TAG_COMPOUND)) {
            this.sbwpw$persistentData = compound.getCompound(SBWPW_FORGE_DATA_KEY).copy();
        }
    }
}
