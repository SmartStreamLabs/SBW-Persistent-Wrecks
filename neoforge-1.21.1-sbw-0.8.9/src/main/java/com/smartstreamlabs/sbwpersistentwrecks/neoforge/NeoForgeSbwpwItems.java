package com.smartstreamlabs.sbwpersistentwrecks.neoforge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwDefuserProgress;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwFireExtinguisherSpray;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwSbwItems;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwWreckInspector;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwWreckRemover;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgeSbwpwItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, SbwpwConstants.MOD_ID);
    private static final DeferredHolder<Item, Item> FIRE_EXTINGUISHER = ITEMS.register("fire_extinguisher", () -> new NeoForgeFireExtinguisherItem(new Item.Properties().stacksTo(1)));

    private NeoForgeSbwpwItems() {
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(NeoForgeSbwpwItems::onBuildCreativeTabs);
    }

    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FIRE_EXTINGUISHER.get());
        }
    }

    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (SbwpwSbwItems.isFireExtinguisher(event.getItemStack()) && SbwpwWreckRemover.canRemove(event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.getEntity().startUsingItem(event.getHand());
            if (event.getEntity() instanceof ServerPlayer player) {
                SbwpwFireExtinguisherSpray.start(player, event.getHand());
            }
            return;
        }

        if (!SbwpwSbwItems.isDefuser(event.getItemStack()) || !SbwpwWreckRemover.canRemove(event.getTarget())) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.isShiftKeyDown()) {
                SbwpwWreckInspector.inspect(player, event.getTarget());
            } else {
                SbwpwDefuserProgress.start(player, event.getTarget(), event.getHand());
            }
        }
    }

    static void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && SbwpwSbwItems.isFireExtinguisher(player.getMainHandItem())
                && SbwpwWreckRemover.canRemove(event.getTarget())) {
            event.setCanceled(true);
            player.startUsingItem(InteractionHand.MAIN_HAND);
            SbwpwFireExtinguisherSpray.start(player, InteractionHand.MAIN_HAND);
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)
                || !player.isShiftKeyDown()
                || !SbwpwSbwItems.isDefuser(player.getMainHandItem())
                || !SbwpwWreckRemover.canRemove(event.getTarget())) {
            return;
        }

        event.setCanceled(true);
        SbwpwWreckInspector.inspect(player, event.getTarget());
    }

    static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !player.isShiftKeyDown()
                || !SbwpwSbwItems.isDefuser(event.getItemStack())) {
            return;
        }

        if (SbwpwWreckInspector.inspectLookedAt(player, 7.0D)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
