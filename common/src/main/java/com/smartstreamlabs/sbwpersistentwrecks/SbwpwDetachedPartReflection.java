package com.smartstreamlabs.sbwpersistentwrecks;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

final class SbwpwDetachedPartReflection {
    private static final String TURRET_WRECK_CLASS = "com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity";
    private static final String TURRET_WRECK_ID = "superbwarfare:turret_wreck";
    private static final float STABLE_HEALTH = 100.0F;
    private static final Map<Class<?>, Optional<Method>> SET_HEALTH_METHODS = new ConcurrentHashMap<>();

    private SbwpwDetachedPartReflection() {
    }

    static boolean isDetachedWreckPart(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (TURRET_WRECK_CLASS.equals(entity.getClass().getName())) {
            return true;
        }
        ResourceLocation typeName = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return TURRET_WRECK_ID.equals(typeName.toString());
    }

    static void keepAlive(Entity entity) {
        setHealth(entity, STABLE_HEALTH);
        entity.setInvisible(false);
        entity.setInvulnerable(true);
    }

    private static void setHealth(Entity entity, float health) {
        Optional<Method> method = SET_HEALTH_METHODS.computeIfAbsent(entity.getClass(), SbwpwDetachedPartReflection::findSetHealth);
        method.ifPresent(setter -> {
            try {
                setter.invoke(entity, health);
            } catch (ReflectiveOperationException ignored) {
            }
        });
    }

    private static Optional<Method> findSetHealth(Class<?> type) {
        try {
            Method method = type.getMethod("setHealth", float.class);
            method.setAccessible(true);
            return Optional.of(method);
        } catch (ReflectiveOperationException ignored) {
            return Optional.empty();
        }
    }
}
