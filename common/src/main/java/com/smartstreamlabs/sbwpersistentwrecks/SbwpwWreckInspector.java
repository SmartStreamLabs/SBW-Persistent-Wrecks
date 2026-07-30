package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class SbwpwWreckInspector {
    private SbwpwWreckInspector() {
    }

    public static boolean inspect(ServerPlayer player, Entity target) {
        if (!SbwpwWreckRemover.canRemove(target)) {
            player.displayClientMessage(Component.literal("Only destroyed Superb Warfare vehicles can be inspected."), true);
            return false;
        }

        SbwpwSalvage.SalvagePreview salvage = SbwpwSalvage.preview(target);
        StatusLine status = status(target);
        RiskLine risk = secondaryExplosionRisk(target);

        player.sendSystemMessage(Component.literal("Superb Warfare Wreck Scan").withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(field("Vehicle", vehicleType(target), ChatFormatting.WHITE));
        player.sendSystemMessage(field("Class", salvage.wreckClass(), ChatFormatting.AQUA));
        player.sendSystemMessage(field("Status", status.text(), status.color()));
        player.sendSystemMessage(field("Burn time", burnTime(target), ChatFormatting.YELLOW));
        player.sendSystemMessage(field("Salvage", salvage.yield() + " yield, common 100%, rare " + salvage.rarePartsChancePercent() + "%", ChatFormatting.GREEN));
        player.sendSystemMessage(field("Secondary explosion", risk.text(), risk.color()));
        player.displayClientMessage(Component.literal("Wreck scan complete. Details in chat.").withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    public static boolean inspectLookedAt(ServerPlayer player, double radius) {
        Entity target = SbwpwVehicleHooks.lookedAtManaged(player, radius);
        if (target == null || !SbwpwWreckRemover.canRemove(target)) {
            player.displayClientMessage(Component.literal("No destroyed wreck in view.").withStyle(ChatFormatting.GRAY), true);
            return false;
        }
        return inspect(player, target);
    }

    private static MutableComponent field(String label, String value, ChatFormatting valueColor) {
        MutableComponent message = Component.literal(" - " + label + ": ").withStyle(ChatFormatting.GRAY);
        message.append(Component.literal(value).withStyle(valueColor));
        return message;
    }

    private static String vehicleType(Entity target) {
        String stored = SbwpwWreckData.entityType(target);
        if (stored != null && !stored.isBlank()) {
            return stored;
        }
        ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        return type == null ? target.getType().toString() : type.toString();
    }

    private static StatusLine status(Entity target) {
        if (SbwpwWreckData.phase(target) == SbwpwPhase.COOLING && SbwpwWreckData.fireSuppressed(target)) {
            return new StatusLine("Fire suppressed", ChatFormatting.GREEN);
        }
        return switch (SbwpwWreckData.phase(target)) {
            case ORIGINAL_SBW_WRECK -> new StatusLine("Destroyed, original SBW burn active", ChatFormatting.RED);
            case EXTENDED_BURNING -> new StatusLine("Burning wreck", ChatFormatting.RED);
            case COOLING -> new StatusLine("Cooling wreck", ChatFormatting.YELLOW);
            case COOLED_WRECK -> new StatusLine("Cooled wreck", ChatFormatting.DARK_GRAY);
            case NORMAL -> new StatusLine("Destroyed wreck", ChatFormatting.GRAY);
        };
    }

    private static String burnTime(Entity target) {
        if (SbwpwWreckData.phase(target) == SbwpwPhase.COOLING && SbwpwWreckData.fireSuppressed(target)) {
            return "Suppressed; no active smoke";
        }
        return switch (SbwpwWreckData.phase(target)) {
            case ORIGINAL_SBW_WRECK -> "Original white bar still active";
            case EXTENDED_BURNING -> time(SbwpwWreckData.extendedTicks(target)) + " extended fire left";
            case COOLING -> time(SbwpwWreckData.coolingTicks(target)) + " cooling smoke left";
            case COOLED_WRECK -> "None";
            case NORMAL -> "Unknown";
        };
    }

    private static RiskLine secondaryExplosionRisk(Entity target) {
        SbwpwConfigView config = SbwpwPlatform.config();
        if (!config.enableSecondaryExplosions()) {
            return new RiskLine("Disabled", ChatFormatting.DARK_GRAY);
        }
        if (SbwpwWreckData.secondaryExplosionDone(target)) {
            return new RiskLine("Resolved", ChatFormatting.GREEN);
        }

        SbwpwPhase phase = SbwpwWreckData.phase(target);
        if (phase == SbwpwPhase.COOLING || phase == SbwpwPhase.COOLED_WRECK) {
            return new RiskLine("Low; wreck is no longer actively burning", ChatFormatting.GREEN);
        }

        if (SbwpwWreckData.secondaryExplosionRolled(target)) {
            int triggerRemaining = SbwpwWreckData.secondaryExplosionTriggerRemainingTicks(target);
            int ticksUntil = Math.max(0, SbwpwWreckData.extendedTicks(target) - triggerRemaining);
            return new RiskLine("Armed; possible in about " + time(ticksUntil), ChatFormatting.RED);
        }

        int chance = (int) Math.round(clamp01(config.secondaryExplosionChance() * secondaryExplosionChanceMultiplier(target)) * 100.0D);
        ChatFormatting color = chance >= 25 ? ChatFormatting.RED : chance >= 12 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
        String tier = chance >= 25 ? "High" : chance >= 12 ? "Medium" : "Low";
        if (phase == SbwpwPhase.ORIGINAL_SBW_WRECK) {
            return new RiskLine(tier + " after white bar expires (" + chance + "%)", color);
        }
        return new RiskLine(tier + " (" + chance + "%)", color);
    }

    private static String time(int ticks) {
        int seconds = Math.max(0, (ticks + 19) / 20);
        if (seconds >= 60) {
            int minutes = seconds / 60;
            int rest = seconds % 60;
            return rest == 0 ? minutes + "m" : minutes + "m " + rest + "s";
        }
        return seconds + "s";
    }

    private static double secondaryExplosionChanceMultiplier(Entity entity) {
        String identity = identity(entity);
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

    private static String identity(Entity entity) {
        return (vehicleType(entity) + " " + entity.getType() + " " + entity.getClass().getName()).toLowerCase(Locale.ROOT);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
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

    private record StatusLine(String text, ChatFormatting color) {
    }

    private record RiskLine(String text, ChatFormatting color) {
    }
}
