package com.smartstreamlabs.sbwpersistentwrecks;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Entity;

public final class SbwpwVehicleReflection {
    private static final Map<Class<?>, Access> CACHE = new ConcurrentHashMap<>();

    private SbwpwVehicleReflection() {
    }

    public static boolean isSbwVehicle(Entity entity) {
        return findVehicleClass(entity.getClass()) != null;
    }

    public static boolean isWreck(Entity entity) {
        Access access = access(entity.getClass());
        if (access == null || access.isWreck == null) {
            return false;
        }
        try {
            return (Boolean) access.isWreck.invoke(entity);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    public static float health(Entity entity) {
        Access access = access(entity.getClass());
        if (access == null || access.getHealth == null) {
            return Float.NaN;
        }
        try {
            return ((Number) access.getHealth.invoke(entity)).floatValue();
        } catch (ReflectiveOperationException ignored) {
            return Float.NaN;
        }
    }

    public static float maxHealth(Entity entity) {
        Access access = access(entity.getClass());
        if (access == null || access.getMaxHealth == null) {
            return Float.NaN;
        }
        try {
            return ((Number) access.getMaxHealth.invoke(entity)).floatValue();
        } catch (ReflectiveOperationException ignored) {
            return Float.NaN;
        }
    }

    public static boolean setHealth(Entity entity, float health) {
        Access access = access(entity.getClass());
        if (access == null || access.setHealth == null) {
            return false;
        }
        try {
            access.setHealth.invoke(entity, health);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static Access access(Class<?> entityClass) {
        return CACHE.computeIfAbsent(entityClass, SbwpwVehicleReflection::createAccess);
    }

    private static Access createAccess(Class<?> entityClass) {
        Class<?> vehicleClass = findVehicleClass(entityClass);
        if (vehicleClass == null) {
            return null;
        }
        return new Access(method(vehicleClass, "isWreck"), method(vehicleClass, "getHealth"), method(vehicleClass, "getMaxHealth"), method(vehicleClass, "setHealth", float.class));
    }

    private static Class<?> findVehicleClass(Class<?> type) {
        Class<?> cursor = type;
        while (cursor != null) {
            if (SbwpwConstants.SBW_VEHICLE_CLASS.equals(cursor.getName())) {
                return cursor;
            }
            cursor = cursor.getSuperclass();
        }
        return null;
    }

    private static Method method(Class<?> type, String name) {
        return method(type, name, new Class<?>[0]);
    }

    private static Method method(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            Method method = type.getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private record Access(Method isWreck, Method getHealth, Method getMaxHealth, Method setHealth) {
    }
}
