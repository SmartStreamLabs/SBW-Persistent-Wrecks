package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class SbwpwWreckData {
    private static final String ROOT = "sbwpersistentwrecks";
    private static final String MANAGED = "ManagedWreck";
    private static final String PHASE = "Phase";
    private static final String ORIGINAL_EXPIRED = "OriginalBarExpired";
    private static final String EXTENDED_TICKS = "RemainingExtendedBurnTicks";
    private static final String COOLING_TICKS = "RemainingCoolingTicks";
    private static final String COOLED_AGE = "CooledWreckAge";
    private static final String CLEANUP_ELIGIBLE = "CleanupEligibility";
    private static final String DESTRUCTION_TIMESTAMP = "DestructionTimestamp";
    private static final String ENTITY_TYPE = "EntityType";
    private static final String ENTITY_UUID = "EntityUuid";
    private static final String LAST_MANAGED_LEVEL_TICK = "LastManagedLevelTick";
    private static final String DETACHED_PART = "DetachedWreckPart";
    private static final String DETACHED_PART_SETTLED = "DetachedPartSettled";
    private static final String DETACHED_PART_FIRST_MANAGED_TICK = "DetachedPartFirstManagedTick";
    private static final String PERSISTENT_VEHICLE = "PersistentVehicle";
    private static final String FIRE_SUPPRESSED = "FireSuppressed";
    private static final String SECONDARY_EXPLOSION_ROLLED = "SecondaryExplosionRolled";
    private static final String SECONDARY_EXPLOSION_DONE = "SecondaryExplosionDone";
    private static final String SECONDARY_EXPLOSION_TRIGGER_REMAINING = "SecondaryExplosionTriggerRemainingTicks";

    private SbwpwWreckData() {
    }

    public static CompoundTag root(Entity entity) {
        return SbwpwEntityData.getPersistentData(entity).getCompound(ROOT);
    }

    public static CompoundTag getOrCreateRoot(Entity entity) {
        CompoundTag tag = SbwpwEntityData.getPersistentData(entity).getCompound(ROOT);
        SbwpwEntityData.getPersistentData(entity).put(ROOT, tag);
        return tag;
    }

    public static boolean isManaged(Entity entity) {
        return root(entity).getBoolean(MANAGED);
    }

    public static void markOriginalWreck(Entity entity) {
        CompoundTag tag = getOrCreateRoot(entity);
        if (!tag.getBoolean(MANAGED)) {
            tag.putBoolean(MANAGED, true);
            tag.putString(PHASE, SbwpwPhase.ORIGINAL_SBW_WRECK.name());
            tag.putBoolean(ORIGINAL_EXPIRED, false);
            tag.putInt(EXTENDED_TICKS, SbwpwPlatform.config().extendedBurnDurationTicks());
            tag.putInt(COOLING_TICKS, SbwpwPlatform.config().coolingDurationTicks());
            tag.putInt(COOLED_AGE, 0);
            tag.putBoolean(CLEANUP_ELIGIBLE, false);
            tag.putBoolean(FIRE_SUPPRESSED, false);
            tag.putLong(DESTRUCTION_TIMESTAMP, System.currentTimeMillis());
            ResourceLocation type = EntityTypeName.nameOf(entity);
            tag.putString(ENTITY_TYPE, type == null ? entity.getType().toString() : type.toString());
            tag.putUUID(ENTITY_UUID, entity.getUUID());
        } else if (phase(entity) == SbwpwPhase.NORMAL) {
            setPhase(entity, SbwpwPhase.ORIGINAL_SBW_WRECK);
        }
    }

    public static void markPersistentVehicle(Entity entity, long gameTime) {
        CompoundTag tag = getOrCreateRoot(entity);
        tag.putBoolean(PERSISTENT_VEHICLE, true);
        if (!tag.contains(DESTRUCTION_TIMESTAMP)) {
            tag.putLong(DESTRUCTION_TIMESTAMP, System.currentTimeMillis());
        }
        if (!tag.contains(ENTITY_TYPE)) {
            ResourceLocation type = EntityTypeName.nameOf(entity);
            tag.putString(ENTITY_TYPE, type == null ? entity.getType().toString() : type.toString());
        }
        if (!tag.hasUUID(ENTITY_UUID)) {
            tag.putUUID(ENTITY_UUID, entity.getUUID());
        }
    }

    public static void markDetachedPart(Entity entity, long gameTime) {
        CompoundTag tag = getOrCreateRoot(entity);
        if (!tag.getBoolean(MANAGED)) {
            tag.putLong(DESTRUCTION_TIMESTAMP, System.currentTimeMillis());
            ResourceLocation type = EntityTypeName.nameOf(entity);
            tag.putString(ENTITY_TYPE, type == null ? entity.getType().toString() : type.toString());
            tag.putUUID(ENTITY_UUID, entity.getUUID());
        }
        tag.putBoolean(MANAGED, true);
        tag.putBoolean(DETACHED_PART, true);
        tag.putBoolean(ORIGINAL_EXPIRED, true);
        if (phase(entity) == SbwpwPhase.NORMAL) {
            tag.putString(PHASE, SbwpwPhase.COOLED_WRECK.name());
        }
        if (!tag.contains(EXTENDED_TICKS)) {
            tag.putInt(EXTENDED_TICKS, 0);
        }
        if (!tag.contains(COOLING_TICKS)) {
            tag.putInt(COOLING_TICKS, 0);
        }
        if (!tag.contains(COOLED_AGE)) {
            tag.putInt(COOLED_AGE, 0);
        }
        tag.putBoolean(CLEANUP_ELIGIBLE, false);
        tag.putBoolean(FIRE_SUPPRESSED, true);
        if (!tag.contains(DETACHED_PART_FIRST_MANAGED_TICK)) {
            tag.putLong(DETACHED_PART_FIRST_MANAGED_TICK, gameTime);
        }
    }

    public static void markOriginalExpired(Entity entity) {
        CompoundTag tag = getOrCreateRoot(entity);
        tag.putBoolean(MANAGED, true);
        tag.putBoolean(ORIGINAL_EXPIRED, true);
        if (phase(entity) == SbwpwPhase.ORIGINAL_SBW_WRECK || phase(entity) == SbwpwPhase.NORMAL) {
            setPhase(entity, SbwpwPhase.EXTENDED_BURNING);
        }
        if (!tag.contains(EXTENDED_TICKS)) {
            tag.putInt(EXTENDED_TICKS, SbwpwPlatform.config().extendedBurnDurationTicks());
        }
        if (!tag.contains(COOLING_TICKS)) {
            tag.putInt(COOLING_TICKS, SbwpwPlatform.config().coolingDurationTicks());
        }
    }

    public static SbwpwPhase phase(Entity entity) {
        String value = root(entity).getString(PHASE);
        if (value.isBlank()) {
            return SbwpwPhase.NORMAL;
        }
        try {
            return SbwpwPhase.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return SbwpwPhase.NORMAL;
        }
    }

    public static void setPhase(Entity entity, SbwpwPhase phase) {
        getOrCreateRoot(entity).putString(PHASE, phase.name());
    }

    public static boolean originalExpired(Entity entity) {
        return root(entity).getBoolean(ORIGINAL_EXPIRED);
    }

    public static boolean isDetachedPart(Entity entity) {
        return root(entity).getBoolean(DETACHED_PART);
    }

    public static boolean isPersistentVehicle(Entity entity) {
        return root(entity).getBoolean(PERSISTENT_VEHICLE);
    }

    public static boolean detachedPartSettled(Entity entity) {
        return root(entity).getBoolean(DETACHED_PART_SETTLED);
    }

    public static void setDetachedPartSettled(Entity entity, boolean settled) {
        getOrCreateRoot(entity).putBoolean(DETACHED_PART_SETTLED, settled);
    }

    public static long detachedPartFirstManagedTick(Entity entity) {
        return root(entity).getLong(DETACHED_PART_FIRST_MANAGED_TICK);
    }

    public static int extendedTicks(Entity entity) {
        return root(entity).getInt(EXTENDED_TICKS);
    }

    public static void setExtendedTicks(Entity entity, int ticks) {
        getOrCreateRoot(entity).putInt(EXTENDED_TICKS, Math.max(0, ticks));
    }

    public static int coolingTicks(Entity entity) {
        return root(entity).getInt(COOLING_TICKS);
    }

    public static void setCoolingTicks(Entity entity, int ticks) {
        getOrCreateRoot(entity).putInt(COOLING_TICKS, Math.max(0, ticks));
    }

    public static int cooledAge(Entity entity) {
        return root(entity).getInt(COOLED_AGE);
    }

    public static void setCooledAge(Entity entity, int ticks) {
        getOrCreateRoot(entity).putInt(COOLED_AGE, Math.max(0, ticks));
    }

    public static boolean cleanupEligible(Entity entity) {
        return root(entity).getBoolean(CLEANUP_ELIGIBLE);
    }

    public static void setCleanupEligible(Entity entity, boolean eligible) {
        getOrCreateRoot(entity).putBoolean(CLEANUP_ELIGIBLE, eligible);
    }

    public static boolean fireSuppressed(Entity entity) {
        return root(entity).getBoolean(FIRE_SUPPRESSED);
    }

    public static void setFireSuppressed(Entity entity, boolean suppressed) {
        getOrCreateRoot(entity).putBoolean(FIRE_SUPPRESSED, suppressed);
    }

    public static boolean secondaryExplosionRolled(Entity entity) {
        return root(entity).getBoolean(SECONDARY_EXPLOSION_ROLLED);
    }

    public static boolean secondaryExplosionDone(Entity entity) {
        return root(entity).getBoolean(SECONDARY_EXPLOSION_DONE);
    }

    public static int secondaryExplosionTriggerRemainingTicks(Entity entity) {
        return root(entity).getInt(SECONDARY_EXPLOSION_TRIGGER_REMAINING);
    }

    public static void setSecondaryExplosionPlanned(Entity entity, int triggerRemainingTicks) {
        CompoundTag tag = getOrCreateRoot(entity);
        tag.putBoolean(SECONDARY_EXPLOSION_ROLLED, true);
        tag.putBoolean(SECONDARY_EXPLOSION_DONE, false);
        tag.putInt(SECONDARY_EXPLOSION_TRIGGER_REMAINING, Math.max(1, triggerRemainingTicks));
    }

    public static void setSecondaryExplosionDone(Entity entity) {
        CompoundTag tag = getOrCreateRoot(entity);
        tag.putBoolean(SECONDARY_EXPLOSION_ROLLED, true);
        tag.putBoolean(SECONDARY_EXPLOSION_DONE, true);
        tag.putInt(SECONDARY_EXPLOSION_TRIGGER_REMAINING, 0);
    }

    public static boolean claimManagedTick(Entity entity, long gameTime) {
        CompoundTag tag = getOrCreateRoot(entity);
        if (tag.contains(LAST_MANAGED_LEVEL_TICK) && tag.getLong(LAST_MANAGED_LEVEL_TICK) == gameTime) {
            return false;
        }
        tag.putLong(LAST_MANAGED_LEVEL_TICK, gameTime);
        return true;
    }

    public static String entityType(Entity entity) {
        return root(entity).getString(ENTITY_TYPE);
    }

    public static UUID entityUuid(Entity entity) {
        CompoundTag tag = root(entity);
        return tag.hasUUID(ENTITY_UUID) ? tag.getUUID(ENTITY_UUID) : entity.getUUID();
    }

    private static final class EntityTypeName {
        private static ResourceLocation nameOf(Entity entity) {
            return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        }
    }
}
