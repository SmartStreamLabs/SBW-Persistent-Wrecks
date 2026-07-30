package com.smartstreamlabs.sbwpersistentwrecks;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class SbwpwWreckRemover {
    private SbwpwWreckRemover() {
    }

    public static boolean canRemove(Entity entity) {
        if (entity == null || entity.isRemoved()) {
            return false;
        }
        return SbwpwWreckData.isManaged(entity)
                || SbwpwDetachedPartReflection.isDetachedWreckPart(entity)
                || (SbwpwVehicleReflection.isSbwVehicle(entity) && SbwpwVehicleReflection.isWreck(entity));
    }

    public static boolean remove(ServerPlayer player, Entity target) {
        if (!canRemove(target)) {
            player.displayClientMessage(Component.literal("Only destroyed Superb Warfare vehicles can be removed."), true);
            return false;
        }

        int recovered = SbwpwSalvage.dropFor(target);
        target.discard();
        player.displayClientMessage(Component.literal("Salvaged destroyed vehicle wreck. Recovered " + recovered + " parts."), true);
        return true;
    }
}
