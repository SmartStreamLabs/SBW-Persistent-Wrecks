package com.smartstreamlabs.sbwpersistentwrecks;

import java.lang.reflect.Method;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/**
 * Access to per-entity persistent custom NBT.
 * <ul>
 *   <li>Forge / NeoForge: uses native {@code Entity#getPersistentData()} when present.</li>
 *   <li>Fabric: uses {@link SbwpwPersistentDataHolder} (mixin), saved under the ForgeData key.</li>
 * </ul>
 */
public final class SbwpwEntityData {
    private static final Method NATIVE_GET_PERSISTENT_DATA = findNativeGetPersistentData();

    private SbwpwEntityData() {
    }

    public static CompoundTag getPersistentData(Entity entity) {
        CompoundTag nativeData = invokeNativePersistentData(entity);
        if (nativeData != null) {
            return nativeData;
        }
        if (entity instanceof SbwpwPersistentDataHolder holder) {
            return holder.sbwpw$getPersistentData();
        }
        throw new IllegalStateException("No persistent data access for " + entity.getClass().getName());
    }

    private static CompoundTag invokeNativePersistentData(Entity entity) {
        if (NATIVE_GET_PERSISTENT_DATA == null) {
            return null;
        }
        try {
            Object result = NATIVE_GET_PERSISTENT_DATA.invoke(entity);
            if (result instanceof CompoundTag tag) {
                return tag;
            }
        } catch (ReflectiveOperationException ignored) {
        }
        return null;
    }

    private static Method findNativeGetPersistentData() {
        try {
            return Entity.class.getMethod("getPersistentData");
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }
}
