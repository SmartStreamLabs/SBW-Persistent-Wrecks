package com.smartstreamlabs.sbwpersistentwrecks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class SbwpwCommands {
    private SbwpwCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sbwpw")
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("SBWPW server config values re-read from the active config spec."), true);
                            return 1;
                        }))
                .then(Commands.literal("info")
                        .executes(context -> info(context.getSource())))
                .then(Commands.literal("remove")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("nearest").executes(context -> removeNearest(context.getSource())))
                        .then(Commands.literal("radius")
                                .then(Commands.argument("blocks", DoubleArgumentType.doubleArg(0.0D, 512.0D))
                                        .executes(context -> removeRadius(context.getSource(), DoubleArgumentType.getDouble(context, "blocks")))))
                        .then(Commands.literal("all").executes(context -> removeAll(context.getSource()))))
                .then(Commands.literal("extinguish")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("nearest").executes(context -> extinguishNearest(context.getSource())))));
    }

    private static int info(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Entity entity = SbwpwVehicleHooks.lookedAtManaged(player, 96.0D);
        if (entity == null) {
            source.sendFailure(Component.literal("No managed wreck found in view."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Entity type: " + SbwpwWreckData.entityType(entity)), false);
        source.sendSuccess(() -> Component.literal("UUID: " + SbwpwWreckData.entityUuid(entity)), false);
        source.sendSuccess(() -> Component.literal("Phase: " + SbwpwWreckData.phase(entity)), false);
        source.sendSuccess(() -> Component.literal("Original white bar expired: " + SbwpwWreckData.originalExpired(entity)), false);
        source.sendSuccess(() -> Component.literal("Remaining extended burn ticks: " + SbwpwWreckData.extendedTicks(entity)), false);
        source.sendSuccess(() -> Component.literal("Remaining cooling ticks: " + SbwpwWreckData.coolingTicks(entity)), false);
        source.sendSuccess(() -> Component.literal("Cooled wreck age ticks: " + SbwpwWreckData.cooledAge(entity)), false);
        source.sendSuccess(() -> Component.literal("Cleanup eligible: " + SbwpwWreckData.cleanupEligible(entity)), false);
        return 1;
    }

    private static int removeNearest(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Entity entity = SbwpwVehicleHooks.nearestManaged(player, 96.0D);
        if (entity == null) {
            source.sendFailure(Component.literal("No managed wreck found nearby."));
            return 0;
        }
        entity.discard();
        source.sendSuccess(() -> Component.literal("Removed nearest managed wreck."), true);
        return 1;
    }

    private static int removeRadius(CommandSourceStack source, double radius) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int count = SbwpwVehicleHooks.removeRadius(player, radius);
        source.sendSuccess(() -> Component.literal("Removed " + count + " managed wreck(s)."), true);
        return count;
    }

    private static int removeAll(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        int count = SbwpwVehicleHooks.removeAllInDimension(level);
        source.sendSuccess(() -> Component.literal("Removed " + count + " managed wreck(s) in this dimension."), true);
        return count;
    }

    private static int extinguishNearest(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Entity entity = SbwpwVehicleHooks.nearestManaged(player, 96.0D);
        if (entity == null) {
            source.sendFailure(Component.literal("No managed wreck found nearby."));
            return 0;
        }
        SbwpwVehicleHooks.extinguish(entity);
        source.sendSuccess(() -> Component.literal("Moved nearest managed wreck into cooling."), true);
        return 1;
    }
}
