package com.smartstreamlabs.sbwpersistentwrecks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class SbwpwSbwItems {
    private static final String DEFUSER_ID = "superbwarfare:defuser";
    private static final String FIRE_EXTINGUISHER_ID = SbwpwConstants.MOD_ID + ":fire_extinguisher";

    private SbwpwSbwItems() {
    }

    public static boolean isDefuser(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return itemId != null && DEFUSER_ID.equals(itemId.toString());
    }

    public static boolean isFireExtinguisher(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return itemId != null && FIRE_EXTINGUISHER_ID.equals(itemId.toString());
    }
}
