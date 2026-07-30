package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SbwpwVehicleHooks {
    private static final Map<ResourceKey<Level>, Map<UUID, Entity>> MANAGED = new HashMap<>();
    private static final float MIN_RENDERABLE_HEALTH_OFFSET = 0.001F;
    private static final float RENDERABLE_HEALTH_FRACTION = 0.000001F;
    private static final int LOADED_WRECK_RESCAN_INTERVAL_TICKS = 20;
    private static final int DETACHED_PART_SETTLE_GRACE_TICKS = 60;
    private static final double DETACHED_PART_SETTLE_SPEED_SQR = 0.0064D;

    private SbwpwVehicleHooks() {
    }

    public static void onVehicleBaseTickHead(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !SbwpwPlatform.config().enabled()) {
            return;
        }
        if (!SbwpwVehicleReflection.isSbwVehicle(entity)) {
            return;
        }

        SbwpwWreckData.markPersistentVehicle(entity, level.getGameTime());

        boolean wreck = SbwpwVehicleReflection.isWreck(entity);
        if (!wreck) {
            return;
        }

        SbwpwWreckData.markOriginalWreck(entity);
        register(level, entity);
        if (SbwpwWreckData.originalExpired(entity)) {
            keepCompletedWreckRenderable(entity, SbwpwVehicleReflection.maxHealth(entity));
            tickManagedCompletedWreck(level, entity);
        }
    }

    public static boolean onCompletedWreckRemoval(Entity entity) {
        if (!SbwpwVehicleReflection.isSbwVehicle(entity) || !SbwpwVehicleReflection.isWreck(entity)) {
            return false;
        }
        float health = SbwpwVehicleReflection.health(entity);
        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        boolean completedOriginalTimer = Float.isFinite(health) && Float.isFinite(maxHealth) && maxHealth > 0.0f && health <= -maxHealth;
        if (!completedOriginalTimer) {
            return false;
        }

        keepCompletedWreckRenderable(entity, maxHealth);
        if (entity.level().isClientSide()) {
            return true;
        }
        if (!(entity.level() instanceof ServerLevel level) || !SbwpwPlatform.config().enabled()) {
            return false;
        }

        SbwpwWreckData.markOriginalWreck(entity);
        register(level, entity);
        SbwpwWreckData.markOriginalExpired(entity);
        tickManagedCompletedWreck(level, entity);
        return true;
    }

    public static boolean onDetachedPartBaseTickHead(Entity entity) {
        if (!SbwpwDetachedPartReflection.isDetachedWreckPart(entity)) {
            return false;
        }

        if (entity.level().isClientSide()) {
            if (shouldClientSuppressDetachedPartTick(entity)) {
                freezeDetachedPart(entity);
                return true;
            }
            return false;
        }

        if (!(entity.level() instanceof ServerLevel level) || !SbwpwPlatform.config().enabled()) {
            return false;
        }

        SbwpwWreckData.markDetachedPart(entity, level.getGameTime());
        register(level, entity);
        SbwpwDetachedPartReflection.keepAlive(entity);

        if (SbwpwWreckData.detachedPartSettled(entity) || canSettleDetachedPart(level, entity)) {
            SbwpwWreckData.setDetachedPartSettled(entity, true);
            freezeDetachedPart(entity);
            return true;
        }

        entity.setNoGravity(false);
        return false;
    }

    public static boolean onDetachedPartRemoval(Entity entity) {
        if (!SbwpwDetachedPartReflection.isDetachedWreckPart(entity)) {
            return false;
        }
        if (entity.level().isClientSide()) {
            SbwpwDetachedPartReflection.keepAlive(entity);
            return true;
        }
        if (!(entity.level() instanceof ServerLevel level) || !SbwpwPlatform.config().enabled()) {
            return false;
        }

        SbwpwWreckData.markDetachedPart(entity, level.getGameTime());
        register(level, entity);
        SbwpwDetachedPartReflection.keepAlive(entity);
        if (canSettleDetachedPart(level, entity)) {
            SbwpwWreckData.setDetachedPartSettled(entity, true);
            freezeDetachedPart(entity);
        }
        return true;
    }

    public static boolean shouldForceEntitySave(Entity entity) {
        if (!SbwpwPlatform.config().enabled()) {
            return false;
        }
        return SbwpwVehicleReflection.isSbwVehicle(entity)
                || SbwpwDetachedPartReflection.isDetachedWreckPart(entity)
                || SbwpwWreckData.isPersistentVehicle(entity)
                || SbwpwWreckData.isManaged(entity);
    }

    public static Entity nearestManaged(ServerPlayer player, double radius) {
        return player.level().getEntities(player, player.getBoundingBox().inflate(radius), SbwpwWreckData::isManaged)
                .stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }

    public static Entity lookedAtManaged(ServerPlayer player, double radius) {
        var eye = player.getEyePosition();
        var look = player.getLookAngle();
        var box = player.getBoundingBox().expandTowards(look.scale(radius)).inflate(2.0D);
        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity entity : player.level().getEntities(player, box, SbwpwWreckData::isManaged)) {
            var toEntity = entity.getBoundingBox().getCenter().subtract(eye);
            double distance = toEntity.length();
            if (distance > radius || distance < 0.001D) {
                continue;
            }
            double anglePenalty = 1.0D - look.dot(toEntity.normalize());
            double score = anglePenalty * 120.0D + distance;
            if (anglePenalty < 0.04D && score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best == null ? nearestManaged(player, Math.min(8.0D, radius)) : best;
    }

    public static int removeRadius(ServerPlayer player, double radius) {
        int[] count = {0};
        player.level().getEntities(player, player.getBoundingBox().inflate(radius), SbwpwWreckData::isManaged)
                .forEach(entity -> {
                    entity.discard();
                    count[0]++;
                });
        return count[0];
    }

    public static int removeAllInDimension(ServerLevel level) {
        Map<UUID, Entity> entities = MANAGED.get(level.dimension());
        if (entities == null) {
            return 0;
        }
        int count = 0;
        for (Entity entity : entities.values().toArray(Entity[]::new)) {
            if (entity != null && !entity.isRemoved() && entity.level() == level) {
                entity.discard();
                count++;
            }
        }
        entities.clear();
        return count;
    }

    public static void onServerLevelTick(ServerLevel level) {
        if (!SbwpwPlatform.config().enabled()) {
            return;
        }

        SbwpwDefuserProgress.tick(level);
        SbwpwFireExtinguisherSpray.prune(level);

        if (level.getGameTime() % LOADED_WRECK_RESCAN_INTERVAL_TICKS == 0) {
            discoverLoadedWrecks(level);
        }

        Map<UUID, Entity> entities = MANAGED.get(level.dimension());
        if (entities == null || entities.isEmpty()) {
            return;
        }

        for (Entity entity : entities.values().toArray(Entity[]::new)) {
            if (entity == null || entity.isRemoved() || entity.level() != level || !SbwpwWreckData.isManaged(entity)) {
                continue;
            }

            if (SbwpwWreckData.isDetachedPart(entity)) {
                tickManagedDetachedPart(level, entity);
                continue;
            }

            SbwpwPhase phase = SbwpwWreckData.phase(entity);
            if (phase == SbwpwPhase.NORMAL) {
                continue;
            }

            if (SbwpwVehicleReflection.isSbwVehicle(entity) && SbwpwVehicleReflection.isWreck(entity)) {
                keepCompletedWreckRenderable(entity, SbwpwVehicleReflection.maxHealth(entity));
            }
            if (phase == SbwpwPhase.ORIGINAL_SBW_WRECK) {
                applyWreckDangerZone(level, entity, 0, false);
                playBurningEffects(level, entity, 0, false);
                continue;
            }
            tickManagedCompletedWreck(level, entity);
        }

        pruneRemoved(level);
    }

    private static void discoverLoadedWrecks(ServerLevel level) {
        for (Entity entity : level.getAllEntities()) {
            if (entity == null || entity.isRemoved() || entity.level() != level) {
                continue;
            }

            if (SbwpwWreckData.isManaged(entity)) {
                registerLoaded(level, entity);
                continue;
            }

            if (SbwpwDetachedPartReflection.isDetachedWreckPart(entity)) {
                SbwpwWreckData.markDetachedPart(entity, level.getGameTime());
                registerLoaded(level, entity);
                continue;
            }

            if (SbwpwVehicleReflection.isSbwVehicle(entity) && SbwpwVehicleReflection.isWreck(entity)) {
                SbwpwWreckData.markOriginalWreck(entity);
                registerLoaded(level, entity);
            }
        }
    }

    public static void extinguish(Entity entity) {
        SbwpwWreckData.markOriginalExpired(entity);
        SbwpwWreckData.setExtendedTicks(entity, 0);
        SbwpwWreckData.setCoolingTicks(entity, SbwpwPlatform.config().coolingDurationTicks());
        SbwpwWreckData.setPhase(entity, SbwpwPhase.COOLING);
        SbwpwWreckData.setFireSuppressed(entity, true);
        SbwpwWreckData.setSecondaryExplosionDone(entity);
        entity.clearFire();
        if (entity.level() instanceof ServerLevel level) {
            register(level, entity);
        }
    }

    public static boolean shouldSuppressSbwLowHealthSmoke(Entity entity) {
        return SbwpwPlatform.config().enabled()
                && SbwpwVehicleReflection.isSbwVehicle(entity)
                && SbwpwVehicleReflection.isWreck(entity);
    }

    private static void tickManagedCompletedWreck(ServerLevel level, Entity entity) {
        if (!SbwpwWreckData.claimManagedTick(entity, level.getGameTime())) {
            return;
        }

        SbwpwPhase phase = SbwpwWreckData.phase(entity);
        if (phase == SbwpwPhase.EXTENDED_BURNING) {
            int remaining = SbwpwWreckData.extendedTicks(entity);
            if (remaining > 0) {
                maybeTriggerSecondaryExplosion(level, entity, remaining);
                SbwpwWreckData.setExtendedTicks(entity, remaining - 1);
                applyWreckDangerZone(level, entity, remaining, true);
                playBurningEffects(level, entity, remaining);
            } else {
                entity.clearFire();
                SbwpwWreckData.setFireSuppressed(entity, false);
                SbwpwWreckData.setPhase(entity, SbwpwPhase.COOLING);
                SbwpwWreckData.setCoolingTicks(entity, SbwpwPlatform.config().coolingDurationTicks());
            }
            return;
        }

        if (phase == SbwpwPhase.COOLING) {
            entity.clearFire();
            int remaining = SbwpwWreckData.coolingTicks(entity);
            if (remaining > 0) {
                SbwpwWreckData.setCoolingTicks(entity, remaining - 1);
                playCoolingEffects(level, entity, remaining);
            } else {
                entity.clearFire();
                SbwpwWreckData.setPhase(entity, SbwpwPhase.COOLED_WRECK);
                SbwpwWreckData.setCleanupEligible(entity, true);
            }
            return;
        }

        if (phase == SbwpwPhase.COOLED_WRECK) {
            int age = SbwpwWreckData.cooledAge(entity) + 1;
            SbwpwWreckData.setCooledAge(entity, age);
            maybeCleanupCooled(level, entity, age);
        }
    }

    private static void tickManagedDetachedPart(ServerLevel level, Entity entity) {
        if (!SbwpwWreckData.claimManagedTick(entity, level.getGameTime())) {
            return;
        }

        SbwpwDetachedPartReflection.keepAlive(entity);
        if (SbwpwWreckData.detachedPartSettled(entity) || canSettleDetachedPart(level, entity)) {
            SbwpwWreckData.setDetachedPartSettled(entity, true);
            freezeDetachedPart(entity);
        } else {
            entity.setNoGravity(false);
        }
    }

    private static boolean canSettleDetachedPart(ServerLevel level, Entity entity) {
        long firstManagedTick = SbwpwWreckData.detachedPartFirstManagedTick(entity);
        if (firstManagedTick > 0 && level.getGameTime() - firstManagedTick < DETACHED_PART_SETTLE_GRACE_TICKS) {
            return false;
        }
        return entity.onGround() && entity.getDeltaMovement().lengthSqr() <= DETACHED_PART_SETTLE_SPEED_SQR;
    }

    private static boolean shouldClientSuppressDetachedPartTick(Entity entity) {
        return entity.tickCount > DETACHED_PART_SETTLE_GRACE_TICKS
                && entity.onGround()
                && entity.getDeltaMovement().lengthSqr() <= DETACHED_PART_SETTLE_SPEED_SQR;
    }

    private static void freezeDetachedPart(Entity entity) {
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setNoGravity(true);
        entity.setInvisible(false);
        entity.setInvulnerable(true);
        entity.clearFire();
    }

    private static void keepCompletedWreckRenderable(Entity entity, float maxHealth) {
        if (Float.isFinite(maxHealth) && maxHealth > 0.0F) {
            float offset = Math.min(maxHealth * 0.01F, Math.max(MIN_RENDERABLE_HEALTH_OFFSET, maxHealth * RENDERABLE_HEALTH_FRACTION));
            SbwpwVehicleReflection.setHealth(entity, -maxHealth + offset);
        }
        entity.setInvisible(false);
    }

    private static void maybeTriggerSecondaryExplosion(ServerLevel level, Entity entity, int remaining) {
        SbwpwConfigView config = SbwpwPlatform.config();
        if (!config.enableSecondaryExplosions()
                || SbwpwWreckData.secondaryExplosionDone(entity)
                || !SbwpwVehicleReflection.isSbwVehicle(entity)
                || !SbwpwVehicleReflection.isWreck(entity)) {
            return;
        }

        if (!SbwpwWreckData.secondaryExplosionRolled(entity)) {
            double chance = clamp01(config.secondaryExplosionChance() * secondaryExplosionChanceMultiplier(entity));
            if (level.random.nextDouble() >= chance) {
                SbwpwWreckData.setSecondaryExplosionDone(entity);
                return;
            }

            int total = Math.max(1, config.extendedBurnDurationTicks());
            int minDelay = Math.max(0, Math.min(config.secondaryExplosionMinDelayTicks(), total));
            int maxDelay = Math.max(minDelay, Math.min(config.secondaryExplosionMaxDelayTicks(), total));
            int delay = minDelay;
            if (maxDelay > minDelay) {
                delay += level.random.nextInt(maxDelay - minDelay + 1);
            }
            int triggerRemaining = Math.max(1, total - delay);
            SbwpwWreckData.setSecondaryExplosionPlanned(entity, triggerRemaining);
        }

        int triggerRemaining = SbwpwWreckData.secondaryExplosionTriggerRemainingTicks(entity);
        if (triggerRemaining > 0 && remaining <= triggerRemaining) {
            doSecondaryExplosion(level, entity);
        } else if (triggerRemaining > 0) {
            playSecondaryExplosionWarning(level, entity, remaining - triggerRemaining);
        }
    }

    private static void playSecondaryExplosionWarning(ServerLevel level, Entity entity, int ticksUntilExplosion) {
        SbwpwConfigView config = SbwpwPlatform.config();
        int warningDistance = config.secondaryExplosionWarningDistance();
        if (!config.enableSecondaryExplosionWarnings()
                || warningDistance <= 0
                || !hasNearbyPlayer(level, entity, warningDistance)) {
            return;
        }

        long effectTick = level.getGameTime();
        double urgency = warningUrgency(ticksUntilExplosion);
        int sparkStride = ticksUntilExplosion <= 100 ? 5 : ticksUntilExplosion <= 400 ? 10 : 24;
        int soundStride = ticksUntilExplosion <= 100 ? 24 : ticksUntilExplosion <= 400 ? 40 : 80;
        int actionbarStride = ticksUntilExplosion <= 100 ? 20 : 40;

        if (config.enableSparks() && effectTick % sparkStride == 0) {
            double width = Math.max(0.75D, entity.getBbWidth() * 0.42D);
            double height = Math.max(0.55D, entity.getBbHeight() * 0.50D);
            int count = Math.max(1, (int) Math.round((1.0D + urgency * 2.0D) * Math.max(0.5D, config.particleDensity())));
            sendParticlesAt(level, entity, ParticleTypes.LAVA, count, width, 0.18D + urgency * 0.12D, width, 0.0D, height);
            if (ticksUntilExplosion <= 400) {
                sendParticlesAt(level, entity, ParticleTypes.FLAME, Math.max(1, count / 2), width * 0.85D, 0.12D, width * 0.85D, 0.015D, height);
            }
        }

        if (config.enableBurningSounds() && effectTick % soundStride == 0) {
            float volume = (float) (0.18D + urgency * 0.42D);
            float pitch = (float) (1.18D + urgency * 0.35D + level.random.nextDouble() * 0.12D);
            level.playSound(null, entity.getX(), entity.getY() + Math.max(0.35D, entity.getBbHeight() * 0.45D), entity.getZ(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, volume, pitch);
        }

        if (effectTick % actionbarStride == 0) {
            warnNearbyPlayers(level, entity, warningDistance, ticksUntilExplosion);
        }
    }

    private static double warningUrgency(int ticksUntilExplosion) {
        if (ticksUntilExplosion <= 100) {
            return 1.0D;
        }
        if (ticksUntilExplosion <= 400) {
            return 0.65D;
        }
        return 0.35D;
    }

    private static void warnNearbyPlayers(ServerLevel level, Entity entity, int distance, int ticksUntilExplosion) {
        double maxDistance = distance * distance;
        ChatFormatting color = ticksUntilExplosion <= 100 ? ChatFormatting.RED : ChatFormatting.GOLD;
        Component warning = Component.literal("Unstable ammunition - keep distance").withStyle(color);
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.distanceToSqr(entity) <= maxDistance) {
                player.displayClientMessage(warning, true);
            }
        }
    }

    private static void doSecondaryExplosion(ServerLevel level, Entity entity) {
        SbwpwWreckData.setSecondaryExplosionDone(entity);
        SbwpwConfigView config = SbwpwPlatform.config();
        double multiplier = secondaryExplosionPowerMultiplier(entity);
        float power = (float) Math.max(0.0D, Math.min(10.0D, config.secondaryExplosionPower() * multiplier));
        double y = entity.getY() + Math.max(0.35D, entity.getBbHeight() * 0.45D);
        level.explode(null, entity.getX(), y, entity.getZ(), power, Level.ExplosionInteraction.NONE);

        sendParticlesAt(level, entity, ParticleTypes.FLAME, 10, 0.85D, 0.35D, 0.85D, 0.06D, Math.max(0.45D, entity.getBbHeight() * 0.45D));
        sendParticlesAt(level, entity, ParticleTypes.LAVA, 4, 0.55D, 0.35D, 0.55D, 0.02D, Math.max(0.45D, entity.getBbHeight() * 0.45D));
        playBlackSmokeColumn(level, entity, Math.max(1.0D, config.particleDensity()) * 1.4D, Math.max(1.0D, entity.getBbWidth()), Math.max(1.0D, entity.getBbHeight()), true, 1, level.getGameTime(), 1.0D);

        if (SbwpwVehicleReflection.isSbwVehicle(entity) && SbwpwVehicleReflection.isWreck(entity)) {
            keepCompletedWreckRenderable(entity, SbwpwVehicleReflection.maxHealth(entity));
        }
    }

    private static void applyWreckDangerZone(ServerLevel level, Entity entity, int remaining, boolean fading) {
        SbwpwConfigView config = SbwpwPlatform.config();
        int interval = Math.max(1, config.wreckDangerIntervalTicks());
        if (!config.enableWreckDangerZones()
                || config.wreckDangerDamage() <= 0.0D
                || SbwpwWreckData.fireSuppressed(entity)
                || level.getGameTime() % interval != 0L) {
            return;
        }

        double intensity = burnIntensity(config, remaining, fading);
        double multiplier = wreckDangerMultiplier(entity);
        float damage = (float) Math.max(0.1D, Math.min(4.0D, config.wreckDangerDamage() * multiplier * (0.55D + intensity * 0.45D)));
        AABB heatBox = wreckDangerBox(entity, multiplier);
        for (Entity target : level.getEntities(entity, heatBox, target -> isWreckDangerTarget(entity, target))) {
            if (target.hurt(level.damageSources().inFire(), damage) && config.enableSparks()) {
                level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + 0.12D, target.getZ(), 1, 0.08D, 0.03D, 0.08D, 0.004D);
            }
        }
    }

    private static AABB wreckDangerBox(Entity entity, double multiplier) {
        double horizontal = 0.14D + Math.min(0.42D, multiplier * 0.10D);
        double vertical = 0.45D + Math.min(0.45D, multiplier * 0.10D);
        return entity.getBoundingBox().inflate(horizontal, vertical, horizontal);
    }

    private static boolean isWreckDangerTarget(Entity wreck, Entity target) {
        return target != wreck
                && target.isAlive()
                && !target.isSpectator()
                && !target.fireImmune()
                && !SbwpwWreckData.isManaged(target)
                && !SbwpwVehicleReflection.isSbwVehicle(target)
                && target.getBoundingBox().maxY >= wreck.getBoundingBox().minY - 0.12D
                && target.getBoundingBox().minY <= wreck.getBoundingBox().maxY + 0.72D;
    }

    private static double wreckDangerMultiplier(Entity entity) {
        String identity = wreckIdentity(entity);
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return 1.55D;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad")) {
            return 1.30D;
        }
        if (containsAny(identity, "truck", "pick_up", "pickup", "speedboat", "boat", "drone", "swarm_drone")) {
            return 0.75D;
        }
        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        if (Float.isFinite(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return 1.50D;
            }
            if (maxHealth >= 400.0F) {
                return 1.25D;
            }
            if (maxHealth <= 120.0F) {
                return 0.75D;
            }
        }
        return 1.0D;
    }

    private static double secondaryExplosionChanceMultiplier(Entity entity) {
        String identity = wreckIdentity(entity);
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return 2.4D;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad")) {
            return 1.8D;
        }
        if (containsAny(identity, "a_10a", "mi_28", "ah_6", "ju_87", "bl_132", "yx_100")) {
            return 1.7D;
        }
        if (containsAny(identity, "rocket", "tow", "hmg", "annihilator", "laser_tower", "waveforce_tower", "hpj_11", "mk_42", "mle_1934", "type_63", "tom_6")) {
            return 2.0D;
        }
        if (containsAny(identity, "drone", "swarm_drone")) {
            return 1.3D;
        }
        if (containsAny(identity, "truck", "pick_up", "pickup", "speedboat", "boat")) {
            return 0.65D;
        }
        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        if (Float.isFinite(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return 2.2D;
            }
            if (maxHealth >= 400.0F) {
                return 1.6D;
            }
            if (maxHealth <= 120.0F) {
                return 0.75D;
            }
        }
        return 1.0D;
    }

    private static double secondaryExplosionPowerMultiplier(Entity entity) {
        String identity = wreckIdentity(entity);
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return 1.35D;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad",
                "rocket", "tow", "hmg", "annihilator", "laser_tower", "waveforce_tower", "hpj_11", "mk_42", "mle_1934", "type_63", "tom_6")) {
            return 1.15D;
        }
        if (containsAny(identity, "truck", "pick_up", "pickup", "speedboat", "boat", "drone", "swarm_drone")) {
            return 0.75D;
        }
        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        if (Float.isFinite(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return 1.30D;
            }
            if (maxHealth <= 120.0F) {
                return 0.70D;
            }
        }
        return 1.0D;
    }

    private static String wreckIdentity(Entity entity) {
        return (SbwpwWreckData.entityType(entity) + " " + entity.getType() + " " + entity.getClass().getName()).toLowerCase(java.util.Locale.ROOT);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static void playBurningEffects(ServerLevel level, Entity entity, int remaining) {
        playBurningEffects(level, entity, remaining, true);
    }

    private static void playBurningEffects(ServerLevel level, Entity entity, int remaining, boolean includeFireAndSparks) {
        SbwpwConfigView config = SbwpwPlatform.config();
        int beaconDistance = config.enableDistantSmokeBeacon() ? config.smokeBeaconDistance() : 0;
        if (!hasNearbyPlayer(level, entity, Math.max(Math.max(config.particleRenderDistance(), config.soundDistance()), beaconDistance))) {
            return;
        }

        int chunkBurning = burningWrecksInChunk(level, entity.chunkPosition());
        boolean overChunkEffectBudget = chunkBurning > config.maximumBurningWrecksPerChunk();

        boolean closePlayer = hasNearbyPlayer(level, entity, 32);
        long effectTick = level.getGameTime();
        double burnIntensity = burnIntensity(config, remaining, includeFireAndSparks);
        double flameIntensity = flameIntensity(config, remaining, includeFireAndSparks);
        int fireStride = (config.reduceDistantEffects() && !closePlayer ? 8 : 3) + (int) Math.round((1.0D - flameIntensity) * 12.0D);
        int smokeStride = (config.reduceDistantEffects() && !closePlayer ? 3 : 2) + (int) Math.round((1.0D - burnIntensity) * 8.0D);

        double density = Math.max(0.1D, config.particleDensity());
        double smokeDensity = density * (0.22D + burnIntensity * 0.78D);
        if (overChunkEffectBudget) {
            smokeDensity *= 0.70D;
        }
        double width = Math.max(1.0D, entity.getBbWidth());
        double height = Math.max(1.0D, entity.getBbHeight());
        double flameRadius = Math.max(0.30D, Math.min(1.25D, width * 0.20D)) * (0.45D + flameIntensity * 0.55D);
        if (includeFireAndSparks && flameIntensity > 0.02D && !overChunkEffectBudget && config.enableExtendedFire() && effectTick % Math.max(1, fireStride) == 0) {
            int baseFlames = Math.max(1, (int) Math.round(5 * density * flameIntensity));
            sendParticlesAt(level, entity, ParticleTypes.FLAME, baseFlames, flameRadius, 0.15D + 0.10D * flameIntensity, flameRadius, 0.010D + 0.020D * flameIntensity, Math.max(0.45D, height * 0.35D));
            if (closePlayer && flameIntensity > 0.35D && effectTick % (fireStride * 2L) == 0) {
                int upperFlames = Math.max(1, (int) Math.round(3 * density * flameIntensity));
                sendParticlesAt(level, entity, ParticleTypes.FLAME, upperFlames, flameRadius * 0.55D, 0.12D, flameRadius * 0.55D, 0.020D + 0.015D * flameIntensity, Math.max(0.8D, height * 0.62D));
            }
        }
        if (config.enableExtendedSmoke() && effectTick % Math.max(1, smokeStride) == 0) {
            playBlackSmokeColumn(level, entity, smokeDensity, width, height, closePlayer, smokeStride, effectTick, burnIntensity);
        }
        if (shouldPlayDistantSmokeBeacon(config, level, entity, effectTick, burnIntensity)) {
            playDistantSmokeBeacon(level, entity, smokeDensity, width, height, effectTick, burnIntensity);
        }
        if (includeFireAndSparks && flameIntensity > 0.18D && !overChunkEffectBudget && config.enableSparks() && effectTick % Math.max(20L, Math.round(20.0D / flameIntensity)) == 0) {
            sendParticlesAt(level, entity, ParticleTypes.LAVA, 1, flameRadius * 0.45D, 0.20D, flameRadius * 0.45D, 0.0D, Math.max(0.45D, height * 0.45D));
        }
        if (includeFireAndSparks && flameIntensity > 0.08D && config.enableBurningSounds() && effectTick % 60L == 0 && hasNearbyPlayer(level, entity, config.soundDistance())) {
            float volume = (float) (0.25D + flameIntensity * 0.70D);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, volume, 0.62F + level.random.nextFloat() * 0.20F);
        }
    }

    private static boolean shouldPlayDistantSmokeBeacon(SbwpwConfigView config, ServerLevel level, Entity entity, long effectTick, double intensity) {
        if (!config.enableDistantSmokeBeacon()
                || !config.enableExtendedSmoke()
                || config.smokeBeaconDistance() <= 48
                || SbwpwWreckData.fireSuppressed(entity)
                || !isLargeSmokeBeaconWreck(entity)
                || !hasPlayerInDistanceBand(level, entity, 48.0D, config.smokeBeaconDistance())) {
            return false;
        }

        int stride = 14 + (int) Math.round((1.0D - clamp01(intensity)) * 24.0D);
        return effectTick % Math.max(1, stride) == 0;
    }

    private static void playDistantSmokeBeacon(ServerLevel level, Entity entity, double density, double width, double height, long effectTick, double intensity) {
        SbwpwConfigView config = SbwpwPlatform.config();
        double clampedIntensity = clamp01(intensity);
        double scale = smokeBeaconScale(entity);
        int count = Math.max(1, Math.min(4, (int) Math.round((0.55D + scale * 0.35D) * density * (0.45D + clampedIntensity * 0.55D))));
        double baseY = Math.max(1.10D, height * 0.82D);
        double sourceSpread = Math.max(0.95D, Math.min(3.85D, width * (0.42D + scale * 0.10D)));
        double plumeHeight = (6.5D + scale * 6.5D) * (0.62D + clampedIntensity * 0.38D);
        Vec3 wind = smokeWind(entity, 0.020D + scale * 0.006D);
        ParticleOptions softSmoke = SbwpwPlatform.distantSmokeParticle();
        ParticleOptions blackCore = SbwpwPlatform.heavySmokeParticle();

        for (int i = 0; i < count; i++) {
            double rise = Math.pow(level.random.nextDouble(), 1.55D) * plumeHeight;
            double spreadAtRise = sourceSpread * (0.55D + rise * 0.105D);
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radial = Math.sqrt(level.random.nextDouble()) * spreadAtRise;
            double windDrift = rise * (1.7D + level.random.nextDouble() * 1.5D);
            double x = entity.getX() + Math.cos(angle) * radial + wind.x * windDrift * 30.0D;
            double y = entity.getY() + baseY + rise + level.random.nextDouble() * 0.55D;
            double z = entity.getZ() + Math.sin(angle) * radial + wind.z * windDrift * 30.0D;
            double lift = 0.026D + clampedIntensity * 0.032D + level.random.nextDouble() * 0.024D;
            double swirl = (level.random.nextDouble() - 0.5D) * (0.014D + rise * 0.0012D);
            ParticleOptions particle = rise < 2.25D && level.random.nextDouble() < 0.34D + clampedIntensity * 0.18D ? blackCore : softSmoke;
            sendDirectedParticle(level, entity, particle, x, y, z, wind.x * (1.05D + rise * 0.08D) + Math.cos(angle) * swirl, lift, wind.z * (1.05D + rise * 0.08D) + Math.sin(angle) * swirl, 48.0D, config.smokeBeaconDistance());
        }

        if (effectTick % 70L == 0) {
            double upperRise = plumeHeight * (0.62D + level.random.nextDouble() * 0.36D);
            double upperSpread = sourceSpread * (1.15D + level.random.nextDouble() * 1.20D);
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radial = Math.sqrt(level.random.nextDouble()) * upperSpread;
            double x = entity.getX() + Math.cos(angle) * radial + wind.x * upperRise * 55.0D;
            double y = entity.getY() + baseY + upperRise;
            double z = entity.getZ() + Math.sin(angle) * radial + wind.z * upperRise * 55.0D;
            sendDirectedParticle(level, entity, softSmoke, x, y, z, wind.x * 1.75D, 0.030D + clampedIntensity * 0.020D, wind.z * 1.75D, 48.0D, config.smokeBeaconDistance());
        }
    }

    private static boolean isLargeSmokeBeaconWreck(Entity entity) {
        String identity = wreckIdentity(entity);
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank",
                "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad", "annihilator", "laser_tower", "waveforce_tower",
                "hpj_11", "mk_42", "mle_1934", "type_63", "tom_6", "a_10a", "mi_28", "ah_6", "ju_87", "bl_132", "yx_100")) {
            return true;
        }

        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        return (Float.isFinite(maxHealth) && maxHealth >= 360.0F)
                || entity.getBbWidth() >= 2.15D
                || entity.getBbHeight() >= 2.0D;
    }

    private static double smokeBeaconScale(Entity entity) {
        float maxHealth = SbwpwVehicleReflection.maxHealth(entity);
        double healthScale = Float.isFinite(maxHealth) ? clamp01((maxHealth - 250.0D) / 650.0D) : 0.45D;
        double sizeScale = clamp01((Math.max(entity.getBbWidth(), entity.getBbHeight()) - 1.8D) / 3.2D);
        String identity = wreckIdentity(entity);
        double classScale = containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "tank") ? 1.0D : 0.55D;
        return 0.70D + Math.max(Math.max(healthScale, sizeScale), classScale) * 0.75D;
    }

    private static Vec3 smokeWind(Entity entity, double strength) {
        long windSeed = entity.getUUID().getLeastSignificantBits() ^ entity.getUUID().getMostSignificantBits();
        double windAngle = (windSeed & 1023L) / 1024.0D * Math.PI * 2.0D;
        double windStrength = strength * (0.75D + ((windSeed >>> 10) & 255L) / 255.0D * 0.55D);
        return new Vec3(Math.cos(windAngle) * windStrength, 0.0D, Math.sin(windAngle) * windStrength);
    }

    private static double burnIntensity(SbwpwConfigView config, int remaining, boolean fading) {
        if (!fading) {
            return 1.0D;
        }
        int total = Math.max(1, config.extendedBurnDurationTicks());
        double ratio = clamp01(remaining / (double) total);
        return 0.10D + Math.pow(ratio, 1.35D) * 0.90D;
    }

    private static double flameIntensity(SbwpwConfigView config, int remaining, boolean includeFireAndSparks) {
        if (!includeFireAndSparks) {
            return 0.0D;
        }
        int total = Math.max(1, config.extendedBurnDurationTicks());
        double ratio = clamp01(remaining / (double) total);
        double normalized = clamp01((ratio - 0.12D) / 0.88D);
        return normalized * normalized * (3.0D - 2.0D * normalized);
    }

    private static void playBlackSmokeColumn(ServerLevel level, Entity entity, double density, double width, double height, boolean closePlayer, int stride, long effectTick, double intensity) {
        double clampedIntensity = clamp01(intensity);
        int blackCount = Math.max(1, (int) Math.round((closePlayer ? 3.2D : 2.8D) * density));
        double baseY = Math.max(0.95D, height * 0.78D);
        double sourceSpread = Math.max(0.45D, Math.min(1.55D, width * 0.24D)) * (0.65D + clampedIntensity * 0.35D);
        double columnRadius = Math.max(0.24D, Math.min(0.88D, width * 0.14D)) * (0.70D + clampedIntensity * 0.30D);
        double yaw = Math.toRadians(entity.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double sideX = Math.cos(yaw);
        double sideZ = Math.sin(yaw);
        long windSeed = entity.getUUID().getLeastSignificantBits() ^ entity.getUUID().getMostSignificantBits();
        double windAngle = (windSeed & 1023L) / 1024.0D * Math.PI * 2.0D;
        double windStrength = 0.006D + ((windSeed >>> 10) & 255L) / 255.0D * 0.006D;
        double windX = Math.cos(windAngle) * windStrength;
        double windZ = Math.sin(windAngle) * windStrength;
        ParticleOptions heavySmoke = SbwpwPlatform.heavySmokeParticle();
        for (int i = 0; i < blackCount; i++) {
            double sourceForward = (level.random.nextDouble() - 0.5D) * sourceSpread * 1.35D;
            double sourceSide = (level.random.nextDouble() - 0.5D) * sourceSpread;
            double sourceX = entity.getX() + forwardX * sourceForward + sideX * sourceSide;
            double sourceZ = entity.getZ() + forwardZ * sourceForward + sideZ * sourceSide;
            double radius = columnRadius * (0.35D + level.random.nextDouble() * 0.65D);
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radial = Math.sqrt(level.random.nextDouble()) * radius;
            double x = sourceX + Math.cos(angle) * radial;
            double y = entity.getY() + baseY + level.random.nextDouble() * 0.28D;
            double z = sourceZ + Math.sin(angle) * radial;
            double swirl = (level.random.nextDouble() - 0.5D) * 0.004D;
            double driftX = windX + Math.cos(angle) * swirl;
            double driftZ = windZ + Math.sin(angle) * swirl;
            double lift = 0.040D + clampedIntensity * 0.075D + level.random.nextDouble() * (0.018D + clampedIntensity * 0.035D);
            sendDirectedParticle(level, entity, heavySmoke, x, y, z, driftX, lift, driftZ);
        }

        if (clampedIntensity > 0.18D && effectTick % (stride * 3L) == 0) {
            int softCount = Math.max(1, (int) Math.round((closePlayer ? 1.8D : 1.4D) * density * clampedIntensity));
            for (int i = 0; i < softCount; i++) {
                double angle = level.random.nextDouble() * Math.PI * 2.0D;
                double radial = Math.sqrt(level.random.nextDouble()) * columnRadius * (1.4D + clampedIntensity * 2.6D);
                double x = entity.getX() + Math.cos(angle) * radial;
                double y = entity.getY() + baseY + 1.2D + clampedIntensity * 2.4D + level.random.nextDouble() * (1.0D + clampedIntensity * 2.2D);
                double z = entity.getZ() + Math.sin(angle) * radial;
                sendDirectedParticle(level, entity, heavySmoke, x, y, z, windX * 1.20D, 0.045D + clampedIntensity * 0.045D + level.random.nextDouble() * 0.025D, windZ * 1.20D);
            }
        }
    }

    private static void playCoolingEffects(ServerLevel level, Entity entity, int remaining) {
        SbwpwConfigView config = SbwpwPlatform.config();
        if (SbwpwWreckData.fireSuppressed(entity)
                || !config.enableCoolingSmoke()
                || !hasNearbyPlayer(level, entity, config.particleRenderDistance())) {
            return;
        }
        int total = Math.max(1, config.coolingDurationTicks());
        double progress = 1.0D - (remaining / (double) total);
        int stride = 8 + (int) (progress * 24.0D);
        long effectTick = level.getGameTime();
        if (effectTick % Math.max(1, stride) != 0) {
            return;
        }
        double coolingIntensity = clamp01(1.0D - progress);
        ParticleOptions smoke = coolingIntensity > 0.45D ? SbwpwPlatform.heavySmokeParticle() : ParticleTypes.SMOKE;
        double spread = 0.25D + coolingIntensity * 0.55D;
        sendParticles(level, entity, smoke, 1, spread, 0.25D + coolingIntensity * 0.25D, spread, 0.002D + coolingIntensity * 0.004D);
        if (config.enableSparks() && coolingIntensity > 0.45D && effectTick % 100L == 0) {
            sendParticles(level, entity, ParticleTypes.LAVA, 1, 0.22D, 0.20D, 0.22D, 0.0D);
        }
    }

    private static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }

    private static void maybeCleanupCooled(ServerLevel level, Entity entity, int cooledAge) {
        SbwpwConfigView config = SbwpwPlatform.config();
        if (!config.keepCooledWrecks()) {
            entity.discard();
            return;
        }
        int lifetime = config.cooledWreckLifetimeTicks();
        if (lifetime > 0 && cooledAge >= lifetime) {
            entity.discard();
            return;
        }
        int interval = Math.max(1, config.cooledWreckCheckIntervalTicks());
        if (level.getGameTime() % interval == 0 && config.removeOldestWhenDimensionLimitIsReached()) {
            enforceDimensionLimit(level, config.maximumPersistentWrecksPerDimension());
        }
    }

    private static void register(ServerLevel level, Entity entity) {
        registerLoaded(level, entity);
        pruneRemoved(level);
    }

    private static void registerLoaded(ServerLevel level, Entity entity) {
        MANAGED.computeIfAbsent(level.dimension(), ignored -> new HashMap<>()).put(entity.getUUID(), entity);
    }

    private static void pruneRemoved(ServerLevel level) {
        Map<UUID, Entity> entities = MANAGED.get(level.dimension());
        if (entities == null) {
            return;
        }
        Iterator<Map.Entry<UUID, Entity>> iterator = entities.entrySet().iterator();
        while (iterator.hasNext()) {
            Entity entity = iterator.next().getValue();
            if (entity == null || entity.isRemoved() || entity.level() != level) {
                iterator.remove();
            }
        }
    }

    private static void enforceDimensionLimit(ServerLevel level, int limit) {
        if (limit <= 0) {
            return;
        }
        pruneRemoved(level);
        Map<UUID, Entity> entities = MANAGED.get(level.dimension());
        if (entities == null || entities.size() <= limit) {
            return;
        }
        entities.values().stream()
                .filter(entity -> entity != null && !entity.isRemoved() && SbwpwWreckData.cleanupEligible(entity))
                .min(Comparator.comparingInt(SbwpwWreckData::cooledAge).reversed())
                .ifPresent(Entity::discard);
    }

    private static int burningWrecksInChunk(ServerLevel level, ChunkPos pos) {
        Map<UUID, Entity> entities = MANAGED.get(level.dimension());
        if (entities == null) {
            return 0;
        }
        int count = 0;
        for (Entity entity : entities.values()) {
            if (entity != null && !entity.isRemoved() && entity.chunkPosition().equals(pos) && SbwpwWreckData.phase(entity) == SbwpwPhase.EXTENDED_BURNING) {
                count++;
            }
        }
        return count;
    }

    private static boolean hasNearbyPlayer(ServerLevel level, Entity entity, double distance) {
        double max = distance * distance;
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.distanceToSqr(entity) <= max) {
                return true;
            }
        }
        return false;
    }

    private static void sendParticles(ServerLevel level, Entity entity, ParticleOptions particle, int count, double dx, double dy, double dz, double speed) {
        sendParticlesAt(level, entity, particle, count, dx, dy, dz, speed, Math.max(0.4D, entity.getBbHeight() * 0.45D));
    }

    private static void sendParticlesAt(ServerLevel level, Entity entity, ParticleOptions particle, int count, double dx, double dy, double dz, double speed, double yOffset) {
        SbwpwConfigView config = SbwpwPlatform.config();
        double x = entity.getX();
        double y = entity.getY() + yOffset;
        double z = entity.getZ();
        double maxDistance = config.particleRenderDistance() * config.particleRenderDistance();
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.distanceToSqr(entity) <= maxDistance) {
                level.sendParticles(player, particle, true, x, y, z, count, dx, dy, dz, speed);
            }
        }
    }

    private static void sendDirectedParticle(ServerLevel level, Entity entity, ParticleOptions particle, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        sendDirectedParticle(level, entity, particle, x, y, z, xSpeed, ySpeed, zSpeed, 0.0D, SbwpwPlatform.config().particleRenderDistance());
    }

    private static void sendDirectedParticle(ServerLevel level, Entity entity, ParticleOptions particle, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, double minDistance, double maxDistance) {
        double minDistanceSqr = Math.max(0.0D, minDistance) * Math.max(0.0D, minDistance);
        double max = Math.max(0.0D, maxDistance);
        double maxDistanceSqr = max * max;
        for (ServerPlayer player : level.players()) {
            double distanceSqr = player.distanceToSqr(entity);
            if (!player.isSpectator() && distanceSqr >= minDistanceSqr && distanceSqr <= maxDistanceSqr) {
                level.sendParticles(player, particle, true, x, y, z, 0, xSpeed, ySpeed, zSpeed, 1.0D);
            }
        }
    }

    private static boolean hasPlayerInDistanceBand(ServerLevel level, Entity entity, double minDistance, double maxDistance) {
        double min = Math.max(0.0D, minDistance) * Math.max(0.0D, minDistance);
        double max = Math.max(0.0D, maxDistance) * Math.max(0.0D, maxDistance);
        for (ServerPlayer player : level.players()) {
            double distance = player.distanceToSqr(entity);
            if (!player.isSpectator() && distance >= min && distance <= max) {
                return true;
            }
        }
        return false;
    }
}
