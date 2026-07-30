package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class SbwpwFireExtinguisherSpray {
    private static final Map<UUID, ActiveSpray> ACTIVE = new HashMap<>();
    private static final double SPRAY_RANGE = 8.0D;
    private static final int BAR_SEGMENTS = 14;

    private SbwpwFireExtinguisherSpray() {
    }

    public static void start(ServerPlayer player, InteractionHand hand) {
        if (!SbwpwSbwItems.isFireExtinguisher(player.getItemInHand(hand))) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        ActiveSpray active = ACTIVE.computeIfAbsent(player.getUUID(), ignored -> new ActiveSpray(level.dimension(), hand));
        active.dimension = level.dimension();
        active.hand = hand;
        active.lastTick = level.getGameTime();
        if (active.startedTick == 0L) {
            active.startedTick = level.getGameTime();
        }
    }

    public static void tickUse(ServerPlayer player, InteractionHand hand) {
        if (!(player.level() instanceof ServerLevel level) || !SbwpwSbwItems.isFireExtinguisher(player.getItemInHand(hand))) {
            stop(player);
            return;
        }

        ActiveSpray active = ACTIVE.computeIfAbsent(player.getUUID(), ignored -> new ActiveSpray(level.dimension(), hand));
        active.dimension = level.dimension();
        active.hand = hand;
        active.lastTick = level.getGameTime();

        playSprayStream(level, player);
        Entity target = findSprayedWreck(player);
        if (target == null) {
            active.progressTicks = Math.max(0, active.progressTicks - 2);
            active.targetId = null;
            active.requiredTicks = 0;
            if (level.getGameTime() % 10L == 0) {
                player.displayClientMessage(Component.literal("Spraying extinguisher - aim at burning wreck").withStyle(ChatFormatting.GRAY), true);
            }
            playSpraySound(level, player, false);
            return;
        }

        if (active.targetId == null || !active.targetId.equals(target.getUUID())) {
            active.targetId = target.getUUID();
            active.requiredTicks = durationTicks(target);
            active.progressTicks = Math.max(0, active.progressTicks / 3);
        }

        active.progressTicks = Math.min(active.requiredTicks, active.progressTicks + 1);
        playImpactEffects(level, player, target);
        showProgress(player, active);
        playSpraySound(level, player, true);

        if (active.progressTicks >= active.requiredTicks) {
            ACTIVE.remove(player.getUUID());
            SbwpwWreckExtinguisher.extinguish(player, target);
            player.stopUsingItem();
        }
    }

    public static void stop(ServerPlayer player) {
        ACTIVE.remove(player.getUUID());
    }

    public static void prune(ServerLevel level) {
        if (ACTIVE.isEmpty()) {
            return;
        }

        long gameTime = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            ActiveSpray active = ACTIVE.get(player.getUUID());
            if (active == null) {
                continue;
            }
            if (!active.dimension.equals(level.dimension())
                    || gameTime - active.lastTick > 6L
                    || !player.isUsingItem()
                    || !SbwpwSbwItems.isFireExtinguisher(player.getItemInHand(active.hand))) {
                ACTIVE.remove(player.getUUID());
            }
        }

        Iterator<Map.Entry<UUID, ActiveSpray>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveSpray active = iterator.next().getValue();
            if (active.dimension.equals(level.dimension()) && gameTime - active.lastTick > 80L) {
                iterator.remove();
            }
        }
    }

    private static Entity findSprayedWreck(ServerPlayer player) {
        Vec3 start = nozzlePosition(player);
        Vec3 direction = sprayDirection(player, start);
        Vec3 end = start.add(direction.scale(SPRAY_RANGE));
        var searchBox = player.getBoundingBox().expandTowards(direction.scale(SPRAY_RANGE)).inflate(3.0D);
        Entity best = null;
        double bestScore = Double.MAX_VALUE;

        for (Entity entity : player.level().getEntities(player, searchBox, SbwpwWreckExtinguisher::canExtinguish)) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 toCenter = center.subtract(start);
            double along = toCenter.dot(direction);
            if (along < 0.20D || along > SPRAY_RANGE) {
                continue;
            }

            Vec3 nearestOnStream = start.add(direction.scale(along));
            double lateralSqr = center.distanceToSqr(nearestOnStream);
            double coneRadius = 0.44D + along * 0.16D + Math.max(0.25D, entity.getBbWidth() * 0.08D);
            boolean directHit = entity.getBoundingBox().inflate(0.82D).clip(start, end).isPresent();
            if (!directHit && lateralSqr > coneRadius * coneRadius) {
                continue;
            }

            double score = along + lateralSqr * 1.8D;
            if (score < bestScore) {
                bestScore = score;
                best = entity;
            }
        }
        return best;
    }

    private static void playSprayStream(ServerLevel level, ServerPlayer player) {
        ParticleOptions foam = SbwpwPlatform.extinguisherFoamParticle();
        Vec3 start = nozzlePosition(player);
        Vec3 direction = sprayDirection(player, start);
        Vec3 side = rightHandVector(player);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        int count = player.isShiftKeyDown() ? 7 : 5;

        for (int i = 0; i < count; i++) {
            double nozzleScatter = level.random.nextDouble() * 0.10D;
            Vec3 origin = start
                    .add(direction.scale(nozzleScatter))
                    .add(side.scale((level.random.nextDouble() - 0.5D) * 0.026D))
                    .add(up.scale((level.random.nextDouble() - 0.5D) * 0.026D));
            double speed = 0.36D + level.random.nextDouble() * 0.12D;
            Vec3 wobble = side.scale((level.random.nextDouble() - 0.5D) * 0.034D)
                    .add(up.scale((level.random.nextDouble() - 0.5D) * 0.032D));
            Vec3 velocity = direction.scale(speed).add(wobble);
            sendDirected(level, foam, origin, velocity);
        }

        if (level.getGameTime() % 3L == 0) {
            Vec3 mistPos = start.add(direction.scale(1.8D + level.random.nextDouble() * 1.6D));
            level.sendParticles(ParticleTypes.POOF, mistPos.x, mistPos.y, mistPos.z, 1, 0.12D, 0.08D, 0.12D, 0.012D);
        }
    }

    private static void playImpactEffects(ServerLevel level, ServerPlayer player, Entity target) {
        Vec3 start = nozzlePosition(player);
        Vec3 direction = sprayDirection(player, start);
        Vec3 end = start.add(direction.scale(SPRAY_RANGE));
        Vec3 center = target.getBoundingBox().getCenter();
        double along = Math.max(0.35D, Math.min(SPRAY_RANGE, center.subtract(start).dot(direction)));
        Vec3 impact = target.getBoundingBox().inflate(0.42D).clip(start, end).orElse(start.add(direction.scale(along)));
        ParticleOptions foam = SbwpwPlatform.extinguisherFoamParticle();
        for (int i = 0; i < 3; i++) {
            Vec3 bounce = new Vec3(
                    (level.random.nextDouble() - 0.5D) * 0.12D,
                    0.035D + level.random.nextDouble() * 0.045D,
                    (level.random.nextDouble() - 0.5D) * 0.12D);
            sendDirected(level, foam, impact, bounce);
        }
        if (level.getGameTime() % 4L == 0) {
            double width = Math.max(0.45D, target.getBbWidth() * 0.22D);
            level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z, 1, width, 0.10D, width, 0.002D);
        }
    }

    private static void playSpraySound(ServerLevel level, ServerPlayer player, boolean contact) {
        long tick = level.getGameTime();
        if (tick % 7L != 0) {
            return;
        }
        Vec3 pos = nozzlePosition(player);
        float volume = contact ? 0.42F : 0.30F;
        float pitch = contact ? 1.55F : 1.75F;
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, volume, pitch + level.random.nextFloat() * 0.12F);
    }

    private static void showProgress(ServerPlayer player, ActiveSpray active) {
        double progress = active.requiredTicks <= 0 ? 0.0D : active.progressTicks / (double) active.requiredTicks;
        int filled = Math.max(0, Math.min(BAR_SEGMENTS, (int) Math.round(progress * BAR_SEGMENTS)));
        int percent = (int) Math.round(progress * 100.0D);
        MutableComponent message = Component.literal("Extinguishing wreck ").withStyle(ChatFormatting.WHITE);
        message.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal("|".repeat(filled)).withStyle(ChatFormatting.AQUA));
        message.append(Component.literal("|".repeat(BAR_SEGMENTS - filled)).withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal(percent + "%").withStyle(ChatFormatting.WHITE));
        player.displayClientMessage(message, true);
    }

    private static int durationTicks(Entity target) {
        if (SbwpwWreckData.phase(target) == SbwpwPhase.COOLING) {
            return 30;
        }
        String identity = identity(target);
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return 125;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad", "annihilator", "laser_tower", "waveforce_tower", "hpj_11")) {
            return 95;
        }
        if (containsAny(identity, "truck", "speedboat", "boat", "pick_up", "pickup", "drone", "swarm_drone")) {
            return 55;
        }
        float maxHealth = SbwpwVehicleReflection.maxHealth(target);
        if (Float.isFinite(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return 125;
            }
            if (maxHealth >= 400.0F) {
                return 90;
            }
            if (maxHealth <= 120.0F) {
                return 50;
            }
        }
        return 75;
    }

    private static Vec3 nozzlePosition(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 hand = rightHandVector(player);
        return eye.add(look.scale(0.64D)).add(hand.scale(0.46D)).add(0.0D, -0.34D, 0.0D);
    }

    private static Vec3 sprayDirection(ServerPlayer player, Vec3 nozzle) {
        Vec3 aim = player.getEyePosition().add(player.getLookAngle().normalize().scale(SPRAY_RANGE));
        return aim.subtract(nozzle).normalize();
    }

    private static Vec3 rightHandVector(ServerPlayer player) {
        double yaw = Math.toRadians(player.getYRot());
        return new Vec3(-Math.cos(yaw), 0.0D, -Math.sin(yaw));
    }

    private static void sendDirected(ServerLevel level, ParticleOptions particle, Vec3 position, Vec3 velocity) {
        level.sendParticles(particle, position.x, position.y, position.z, 0, velocity.x, velocity.y, velocity.z, 1.0D);
    }

    private static String identity(Entity target) {
        ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        String storedType = SbwpwWreckData.entityType(target);
        String className = target.getClass().getName();
        return (storedType + " " + type + " " + className).toLowerCase(Locale.ROOT);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static final class ActiveSpray {
        private ResourceKey<Level> dimension;
        private InteractionHand hand;
        private UUID targetId;
        private int progressTicks;
        private int requiredTicks;
        private long startedTick;
        private long lastTick;

        private ActiveSpray(ResourceKey<Level> dimension, InteractionHand hand) {
            this.dimension = dimension;
            this.hand = hand;
        }
    }
}
