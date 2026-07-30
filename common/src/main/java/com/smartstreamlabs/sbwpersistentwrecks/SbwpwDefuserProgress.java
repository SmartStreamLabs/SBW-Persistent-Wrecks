package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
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

public final class SbwpwDefuserProgress {
    private static final Map<UUID, ActiveDefuse> ACTIVE = new HashMap<>();
    private static final double MAX_DEFUSE_DISTANCE = 7.0D;
    private static final int BAR_SEGMENTS = 12;

    private SbwpwDefuserProgress() {
    }

    public static boolean start(ServerPlayer player, Entity target, InteractionHand hand) {
        if (!SbwpwWreckRemover.canRemove(target)) {
            player.displayClientMessage(Component.literal("Only destroyed Superb Warfare vehicles can be removed."), true);
            return false;
        }

        UUID playerId = player.getUUID();
        ActiveDefuse current = ACTIVE.get(playerId);
        if (current != null && current.targetId.equals(target.getUUID()) && current.hand == hand) {
            showProgress(player, current, player.level().getGameTime());
            return true;
        }

        ServerLevel level = (ServerLevel) player.level();
        ActiveDefuse active = new ActiveDefuse(level.dimension(), target.getUUID(), hand, durationTicks(target), level.getGameTime());
        ACTIVE.put(playerId, active);
        player.displayClientMessage(progressMessage(0.0D), true);
        playWorkEffects(level, player, target, true);
        return true;
    }

    public static void tick(ServerLevel level) {
        if (ACTIVE.isEmpty()) {
            return;
        }

        for (ServerPlayer player : level.players()) {
            ActiveDefuse active = ACTIVE.get(player.getUUID());
            if (active == null) {
                continue;
            }

            if (!active.dimension.equals(level.dimension())) {
                cancel(player, "Defuse cancelled.");
                continue;
            }

            Entity target = level.getEntity(active.targetId);
            if (!canContinue(player, target, active.hand)) {
                cancel(player, "Defuse cancelled.");
                continue;
            }

            long elapsed = Math.max(0L, level.getGameTime() - active.startTick);
            if (elapsed >= active.durationTicks) {
                ACTIVE.remove(player.getUUID());
                playFinishEffects(level, player, target);
                SbwpwWreckRemover.remove(player, target);
                continue;
            }

            showProgress(player, active, level.getGameTime());
            if (level.getGameTime() % 8L == 0) {
                playWorkEffects(level, player, target, false);
            }
        }
    }

    private static boolean canContinue(ServerPlayer player, Entity target, InteractionHand hand) {
        if (target == null || !player.isAlive() || player.isSpectator() || !SbwpwWreckRemover.canRemove(target)) {
            return false;
        }
        if (!SbwpwSbwItems.isDefuser(player.getItemInHand(hand))) {
            return false;
        }
        if (player.distanceToSqr(target) > MAX_DEFUSE_DISTANCE * MAX_DEFUSE_DISTANCE) {
            return false;
        }
        return isLookingAt(player, target, MAX_DEFUSE_DISTANCE);
    }

    private static void cancel(ServerPlayer player, String message) {
        ACTIVE.remove(player.getUUID());
        player.displayClientMessage(Component.literal(message), true);
    }

    private static boolean isLookingAt(ServerPlayer player, Entity target, double radius) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(radius));
        return target.getBoundingBox().inflate(1.35D).clip(eye, end).isPresent();
    }

    private static void showProgress(ServerPlayer player, ActiveDefuse active, long gameTime) {
        long elapsed = Math.max(0L, gameTime - active.startTick);
        double progress = Math.min(1.0D, elapsed / (double) Math.max(1, active.durationTicks));
        player.displayClientMessage(progressMessage(progress), true);
    }

    private static Component progressMessage(double progress) {
        int filled = Math.max(0, Math.min(BAR_SEGMENTS, (int) Math.round(progress * BAR_SEGMENTS)));
        int percent = (int) Math.round(progress * 100.0D);
        MutableComponent message = Component.literal("Defusing wreck ").withStyle(ChatFormatting.WHITE);
        message.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal("|".repeat(filled)).withStyle(ChatFormatting.GREEN));
        message.append(Component.literal("|".repeat(BAR_SEGMENTS - filled)).withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
        message.append(Component.literal(percent + "%").withStyle(ChatFormatting.WHITE));
        return message;
    }

    private static int durationTicks(Entity target) {
        SbwpwConfigView config = SbwpwPlatform.config();
        int min = Math.max(20, config.defuserMinDurationTicks());
        int max = Math.max(min, config.defuserMaxDurationTicks());
        double weight = durationWeight(target);
        return min + (int) Math.round((max - min) * weight);
    }

    private static double durationWeight(Entity target) {
        String identity = identity(target);
        if (SbwpwWreckData.isDetachedPart(target) || SbwpwDetachedPartReflection.isDetachedWreckPart(target)) {
            return 0.20D;
        }
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return 1.0D;
        }
        if (containsAny(identity, "annihilator", "laser_tower", "waveforce_tower", "hpj_11", "mk_42", "mle_1934", "type_63", "tom_6")) {
            return 0.85D;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad", "a_10a", "mi_28", "ah_6", "ju_87", "bl_132", "yx_100")) {
            return 0.70D;
        }
        if (containsAny(identity, "truck", "speedboat", "boat")) {
            return 0.45D;
        }
        if (containsAny(identity, "pick_up", "pickup", "wheel_chair", "drone", "swarm_drone")) {
            return 0.30D;
        }

        float maxHealth = SbwpwVehicleReflection.maxHealth(target);
        if (Float.isFinite(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return 1.0D;
            }
            if (maxHealth >= 400.0F) {
                return 0.70D;
            }
            if (maxHealth <= 120.0F) {
                return 0.30D;
            }
        }
        return 0.55D;
    }

    private static void playWorkEffects(ServerLevel level, ServerPlayer player, Entity target, boolean firstTick) {
        if (!SbwpwPlatform.config().enableDefuserEffects()) {
            return;
        }
        double width = Math.max(0.45D, target.getBbWidth() * 0.35D);
        double height = Math.max(0.45D, target.getBbHeight() * 0.45D);
        double x = target.getX() + (level.random.nextDouble() - 0.5D) * width;
        double y = target.getY() + height + level.random.nextDouble() * 0.25D;
        double z = target.getZ() + (level.random.nextDouble() - 0.5D) * width;

        level.sendParticles(player, ParticleTypes.SMOKE, true, x, y, z, 1, 0.12D, 0.06D, 0.12D, 0.004D);
        if (level.getGameTime() % 16L == 0 || firstTick) {
            level.sendParticles(player, ParticleTypes.LAVA, true, x, y, z, 1, 0.06D, 0.04D, 0.06D, 0.0D);
            level.playSound(null, x, y, z, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 0.18F, 1.45F + level.random.nextFloat() * 0.20F);
        }
    }

    private static void playFinishEffects(ServerLevel level, ServerPlayer player, Entity target) {
        if (SbwpwPlatform.config().enableDefuserEffects()) {
            double y = target.getY() + Math.max(0.55D, target.getBbHeight() * 0.50D);
            level.sendParticles(player, ParticleTypes.POOF, true, target.getX(), y, target.getZ(), 12, 0.45D, 0.20D, 0.45D, 0.02D);
        }
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 0.82F + level.random.nextFloat() * 0.12F);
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

    private record ActiveDefuse(ResourceKey<Level> dimension, UUID targetId, InteractionHand hand, int durationTicks, long startTick) {
    }
}
