package com.smartstreamlabs.sbwpersistentwrecks.fabric;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwDefuserProgress;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwFireExtinguisherSpray;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwSbwItems;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwWreckInspector;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwWreckRemover;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class FabricSbwpwItems {
    public static final Item FIRE_EXTINGUISHER = new FabricFireExtinguisherItem(new Item.Properties().stacksTo(1));

    private FabricSbwpwItems() {
    }

    static void register() {
        Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SbwpwConstants.MOD_ID, "fire_extinguisher"),
                FIRE_EXTINGUISHER);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(FIRE_EXTINGUISHER));

        // Register early so HIGHEST-priority NeoForge cancel semantics are preserved (first non-pass wins).
        UseEntityCallback.EVENT.register(FabricSbwpwItems::onEntityInteract);
        AttackEntityCallback.EVENT.register(FabricSbwpwItems::onAttackEntity);
        UseItemCallback.EVENT.register(FabricSbwpwItems::onRightClickItem);
    }

    private static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, net.minecraft.world.entity.Entity target, net.minecraft.world.phys.EntityHitResult hitResult) {
        ItemStack stack = player.getItemInHand(hand);

        if (SbwpwSbwItems.isFireExtinguisher(stack) && SbwpwWreckRemover.canRemove(target)) {
            player.startUsingItem(hand);
            if (player instanceof ServerPlayer serverPlayer) {
                SbwpwFireExtinguisherSpray.start(serverPlayer, hand);
            }
            return InteractionResult.SUCCESS;
        }

        if (!SbwpwSbwItems.isDefuser(stack) || !SbwpwWreckRemover.canRemove(target)) {
            return InteractionResult.PASS;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.isShiftKeyDown()) {
                SbwpwWreckInspector.inspect(serverPlayer, target);
            } else {
                SbwpwDefuserProgress.start(serverPlayer, target, hand);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult onAttackEntity(Player player, Level level, InteractionHand hand, net.minecraft.world.entity.Entity target, net.minecraft.world.phys.EntityHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer
                && SbwpwSbwItems.isFireExtinguisher(serverPlayer.getMainHandItem())
                && SbwpwWreckRemover.canRemove(target)) {
            serverPlayer.startUsingItem(InteractionHand.MAIN_HAND);
            SbwpwFireExtinguisherSpray.start(serverPlayer, InteractionHand.MAIN_HAND);
            return InteractionResult.SUCCESS;
        }

        if (!(player instanceof ServerPlayer serverPlayer)
                || !serverPlayer.isShiftKeyDown()
                || !SbwpwSbwItems.isDefuser(serverPlayer.getMainHandItem())
                || !SbwpwWreckRemover.canRemove(target)) {
            return InteractionResult.PASS;
        }

        SbwpwWreckInspector.inspect(serverPlayer, target);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResultHolder<ItemStack> onRightClickItem(Player player, Level level, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)
                || !serverPlayer.isShiftKeyDown()
                || !SbwpwSbwItems.isDefuser(stack)) {
            return InteractionResultHolder.pass(stack);
        }

        if (SbwpwWreckInspector.inspectLookedAt(serverPlayer, 7.0D)) {
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }
}
