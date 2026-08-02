package com.smartstreamlabs.sbwpersistentwrecks;

import net.minecraft.nbt.CompoundTag;

/**
 * Fabric substitute for NeoForge {@code Entity#getPersistentData()}.
 * Implemented by a mixin on {@link net.minecraft.world.entity.Entity}.
 */
public interface SbwpwPersistentDataHolder {
    CompoundTag sbwpw$getPersistentData();
}
