package com.smartstreamlabs.sbwpersistentwrecks.neoforge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwFireExtinguisherSpray;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public final class NeoForgeFireExtinguisherItem extends Item {
    private static final int USE_DURATION = 72000;

    public NeoForgeFireExtinguisherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        player.startUsingItem(usedHand);
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            SbwpwFireExtinguisherSpray.start(serverPlayer, usedHand);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (!level.isClientSide() && livingEntity instanceof ServerPlayer serverPlayer) {
            SbwpwFireExtinguisherSpray.tickUse(serverPlayer, livingEntity.getUsedItemHand());
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!level.isClientSide() && livingEntity instanceof ServerPlayer serverPlayer) {
            SbwpwFireExtinguisherSpray.stop(serverPlayer);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }
}
