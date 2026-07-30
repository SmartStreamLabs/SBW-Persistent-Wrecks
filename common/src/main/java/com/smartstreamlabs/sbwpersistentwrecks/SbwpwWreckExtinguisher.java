package com.smartstreamlabs.sbwpersistentwrecks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public final class SbwpwWreckExtinguisher {
    private static final double LOOK_DISTANCE = 7.0D;

    private SbwpwWreckExtinguisher() {
    }

    public static boolean canExtinguish(Entity entity) {
        if (!SbwpwWreckRemover.canRemove(entity) || SbwpwWreckData.isDetachedPart(entity)) {
            return false;
        }
        SbwpwPhase phase = SbwpwWreckData.phase(entity);
        if (phase == SbwpwPhase.ORIGINAL_SBW_WRECK || phase == SbwpwPhase.EXTENDED_BURNING) {
            return true;
        }
        if (phase == SbwpwPhase.COOLING && !SbwpwWreckData.fireSuppressed(entity)) {
            return true;
        }
        return phase == SbwpwPhase.NORMAL && SbwpwVehicleReflection.isSbwVehicle(entity) && SbwpwVehicleReflection.isWreck(entity);
    }

    public static boolean extinguish(ServerPlayer player, Entity target) {
        if (!SbwpwWreckRemover.canRemove(target)) {
            player.displayClientMessage(Component.literal("Only burning Superb Warfare wrecks can be extinguished."), true);
            return false;
        }
        if (!canExtinguish(target)) {
            player.displayClientMessage(Component.literal("This wreck is already cooling.").withStyle(ChatFormatting.GRAY), true);
            return false;
        }

        SbwpwVehicleHooks.extinguish(target);
        if (target.level() instanceof ServerLevel level) {
            playExtinguishEffects(level, target);
        }
        player.displayClientMessage(Component.literal("Wreck fire suppressed. Cooling phase started.").withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    public static boolean extinguishLookedAt(ServerPlayer player) {
        Entity target = SbwpwVehicleHooks.lookedAtManaged(player, LOOK_DISTANCE);
        if (target == null) {
            player.displayClientMessage(Component.literal("No burning wreck in view.").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        return extinguish(player, target);
    }

    private static void playExtinguishEffects(ServerLevel level, Entity target) {
        double width = Math.max(0.75D, target.getBbWidth() * 0.45D);
        double height = Math.max(0.45D, target.getBbHeight() * 0.45D);
        double y = target.getY() + Math.max(0.35D, target.getBbHeight() * 0.45D);
        level.sendParticles(ParticleTypes.POOF, target.getX(), y, target.getZ(), 26, width, height, width, 0.020D);
        level.sendParticles(SbwpwPlatform.extinguisherFoamParticle(), target.getX(), y + 0.10D, target.getZ(), 18, width * 0.60D, height * 0.35D, width * 0.60D, 0.012D);
        level.playSound(null, target.getX(), y, target.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.9F, 1.0F);
    }
}
