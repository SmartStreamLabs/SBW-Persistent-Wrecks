package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public final class SbwpwSalvage {
    private SbwpwSalvage() {
    }

    public static int dropFor(Entity target) {
        DropSink drops = new DropSink(target);
        SalvageClass salvageClass = classify(target);

        if (salvageClass == SalvageClass.DETACHED_PART) {
            drops.add("superbwarfare:steel_ingot", 1, 3, Items.IRON_INGOT);
            drops.chance("superbwarfare:copper_plate", 0.35F, 1, 2, Items.COPPER_INGOT);
            drops.chance("minecraft:redstone", 0.25F, 1, 2, Items.REDSTONE);
            return drops.spawn();
        }

        addCommonFrame(drops, salvageClass);

        switch (salvageClass) {
            case DRONE -> addDrone(drops);
            case LIGHT -> addLightVehicle(drops);
            case WHEELED -> addWheeledVehicle(drops);
            case APC -> addApc(drops);
            case TANK -> addTank(drops);
            case AIRCRAFT -> addAircraft(drops);
            case NAVAL -> addNaval(drops);
            case TURRET -> addTurret(drops);
            default -> addDefaultVehicle(drops);
        }

        return drops.spawn();
    }

    public static SalvagePreview preview(Entity target) {
        SalvageClass salvageClass = classify(target);
        return switch (salvageClass) {
            case DETACHED_PART -> new SalvagePreview("Detached part", "Small", 35);
            case DRONE -> new SalvagePreview("Drone", "Small", 70);
            case LIGHT -> new SalvagePreview("Light vehicle", "Light", 65);
            case WHEELED -> new SalvagePreview("Wheeled vehicle", "Medium", 85);
            case APC -> new SalvagePreview("Armored vehicle", "High", 55);
            case TANK -> new SalvagePreview("Tank", "Very high", 75);
            case AIRCRAFT -> new SalvagePreview("Aircraft", "High", 60);
            case NAVAL -> new SalvagePreview("Naval vehicle", "Medium", 45);
            case TURRET -> new SalvagePreview("Weapon system", "High", 50);
            case DEFAULT -> new SalvagePreview("Vehicle", "Medium", 45);
        };
    }

    private static void addCommonFrame(DropSink drops, SalvageClass salvageClass) {
        int steelMin = switch (salvageClass) {
            case TANK, TURRET -> 8;
            case APC, AIRCRAFT -> 5;
            case WHEELED -> 4;
            case NAVAL, LIGHT -> 2;
            default -> 3;
        };
        int steelMax = switch (salvageClass) {
            case TANK, TURRET -> 16;
            case APC, AIRCRAFT -> 11;
            case WHEELED -> 8;
            case NAVAL, LIGHT -> 5;
            default -> 7;
        };

        drops.add("superbwarfare:steel_ingot", steelMin, steelMax, Items.IRON_INGOT);
        drops.chance("superbwarfare:copper_plate", 0.70F, 1, 3, Items.COPPER_INGOT);
        drops.chance("minecraft:redstone", 0.65F, 1, 4, Items.REDSTONE);
        drops.chance("superbwarfare:longer_wire", 0.45F, 1, 2, Items.REDSTONE);
    }

    private static void addDrone(DropSink drops) {
        drops.add("superbwarfare:motor", 1, 2, Items.REDSTONE);
        drops.chance("superbwarfare:propeller", 0.70F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:small_battery_pack", 0.35F, 1, 1, Items.REDSTONE);
        drops.chance("minecraft:gunpowder", 0.35F, 1, 3, Items.GUNPOWDER);
    }

    private static void addLightVehicle(DropSink drops) {
        drops.chance("superbwarfare:wheel", 0.65F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_motor", 0.25F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:motor", 0.55F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:medium_battery_pack", 0.35F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:light_armament_module", 0.16F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:heavy_ammo", 0.25F, 2, 6, Items.GUNPOWDER);
    }

    private static void addWheeledVehicle(DropSink drops) {
        drops.chance("superbwarfare:wheel", 0.85F, 2, 4, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_motor", 0.35F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.45F, 1, 1, Items.REDSTONE);
        drops.chance("minecraft:chest", 0.30F, 1, 2, Items.CHEST);
        drops.chance("superbwarfare:light_armament_module", 0.14F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_armament_module", 0.08F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:heavy_ammo", 0.25F, 3, 8, Items.GUNPOWDER);
    }

    private static void addApc(DropSink drops) {
        drops.chance("superbwarfare:track", 0.45F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:wheel", 0.35F, 2, 4, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_motor", 0.45F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.55F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:medium_armament_module", 0.20F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:vehicle_gun", 0.14F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:heavy_ammo", 0.45F, 4, 12, Items.GUNPOWDER);
        drops.chance("superbwarfare:small_shell_he", 0.18F, 1, 3, Items.GUNPOWDER);
    }

    private static void addTank(DropSink drops) {
        drops.chance("superbwarfare:track", 0.75F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_motor", 0.55F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.45F, 1, 2, Items.REDSTONE);
        drops.chance("superbwarfare:large_battery_pack", 0.20F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:heavy_armament_module", 0.18F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:vehicle_gun", 0.20F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_shell_he", 0.30F, 1, 3, Items.GUNPOWDER);
        drops.chance("superbwarfare:heavy_ammo", 0.55F, 6, 16, Items.GUNPOWDER);
    }

    private static void addAircraft(DropSink drops) {
        drops.chance("superbwarfare:large_motor", 0.60F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_propeller", 0.45F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:propeller", 0.55F, 1, 3, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.50F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:large_battery_pack", 0.22F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:missile_engine", 0.16F, 1, 1, Items.GUNPOWDER);
        drops.chance("superbwarfare:heavy_armament_module", 0.12F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:heavy_ammo", 0.38F, 5, 12, Items.GUNPOWDER);
    }

    private static void addNaval(DropSink drops) {
        drops.chance("superbwarfare:large_motor", 0.38F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:motor", 0.45F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:large_propeller", 0.35F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:propeller", 0.45F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:small_battery_pack", 0.28F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:light_armament_module", 0.16F, 1, 1, Items.IRON_INGOT);
    }

    private static void addTurret(DropSink drops) {
        drops.chance("superbwarfare:large_motor", 0.35F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.50F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:large_battery_pack", 0.22F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:heavy_armament_module", 0.18F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:laser_unit", 0.22F, 1, 4, Items.REDSTONE);
        drops.chance("superbwarfare:vehicle_gun", 0.18F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:large_shell_he", 0.22F, 1, 2, Items.GUNPOWDER);
    }

    private static void addDefaultVehicle(DropSink drops) {
        drops.chance("superbwarfare:large_motor", 0.25F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:medium_battery_pack", 0.35F, 1, 1, Items.REDSTONE);
        drops.chance("superbwarfare:wheel", 0.25F, 1, 2, Items.IRON_INGOT);
        drops.chance("superbwarfare:track", 0.20F, 1, 1, Items.IRON_INGOT);
        drops.chance("superbwarfare:heavy_ammo", 0.20F, 2, 6, Items.GUNPOWDER);
    }

    private static SalvageClass classify(Entity target) {
        String identity = identity(target);

        if (SbwpwWreckData.isDetachedPart(target) || SbwpwDetachedPartReflection.isDetachedWreckPart(target)) {
            return SalvageClass.DETACHED_PART;
        }
        if (containsAny(identity, "drone", "swarm_drone")) {
            return SalvageClass.DRONE;
        }
        if (containsAny(identity, "ah_6", "mi_28", "a_10a", "ju_87", "bl_132", "yx_100")) {
            return SalvageClass.AIRCRAFT;
        }
        if (containsAny(identity, "speedboat", "boat")) {
            return SalvageClass.NAVAL;
        }
        if (containsAny(identity, "annihilator", "laser_tower", "waveforce_tower", "hpj_11", "mk_42", "mle_1934", "type_63", "tom_6")) {
            return SalvageClass.TURRET;
        }
        if (containsAny(identity, "m_1a_2", "t_90a", "ztz_99a", "prism_tank", "kv_16", "plz_05", "tank")) {
            return SalvageClass.TANK;
        }
        if (containsAny(identity, "bmp_2", "bradley", "lav_150", "lav_25", "lav_ad")) {
            return SalvageClass.APC;
        }
        if (containsAny(identity, "truck")) {
            return SalvageClass.WHEELED;
        }
        if (containsAny(identity, "pick_up", "pickup", "wheel_chair")) {
            return SalvageClass.LIGHT;
        }

        float maxHealth = SbwpwVehicleReflection.maxHealth(target);
        if (!Float.isNaN(maxHealth)) {
            if (maxHealth >= 700.0F) {
                return SalvageClass.TANK;
            }
            if (maxHealth >= 400.0F) {
                return SalvageClass.APC;
            }
            if (maxHealth <= 120.0F) {
                return SalvageClass.LIGHT;
            }
        }
        return SalvageClass.DEFAULT;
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

    private enum SalvageClass {
        DETACHED_PART,
        DRONE,
        LIGHT,
        WHEELED,
        APC,
        TANK,
        AIRCRAFT,
        NAVAL,
        TURRET,
        DEFAULT
    }

    public record SalvagePreview(String wreckClass, String yield, int rarePartsChancePercent) {
    }

    private static final class DropSink {
        private final Entity target;
        private final RandomSource random;
        private final java.util.List<ItemStack> stacks = new java.util.ArrayList<>();

        private DropSink(Entity target) {
            this.target = target;
            this.random = target.level().random;
        }

        private void add(String itemId, int min, int max, Item fallback) {
            stacks.add(stack(itemId, count(min, max), fallback));
        }

        private void chance(String itemId, float chance, int min, int max, Item fallback) {
            if (random.nextFloat() < chance) {
                add(itemId, min, max, fallback);
            }
        }

        private int spawn() {
            int recovered = 0;
            Level level = target.level();
            for (ItemStack stack : stacks) {
                if (stack.isEmpty()) {
                    continue;
                }
                recovered += stack.getCount();
                ItemEntity itemEntity = new ItemEntity(level, target.getX(), target.getY() + 0.35D, target.getZ(), stack);
                itemEntity.setDeltaMovement((random.nextDouble() - 0.5D) * 0.25D, 0.18D + random.nextDouble() * 0.12D, (random.nextDouble() - 0.5D) * 0.25D);
                level.addFreshEntity(itemEntity);
            }
            return recovered;
        }

        private int count(int min, int max) {
            if (max <= min) {
                return min;
            }
            return min + random.nextInt(max - min + 1);
        }

        private static ItemStack stack(String itemId, int count, Item fallback) {
            ResourceLocation id = ResourceLocation.tryParse(itemId);
            if (id == null) {
                return new ItemStack(fallback, count);
            }
            return BuiltInRegistries.ITEM.getOptional(id)
                    .map(item -> new ItemStack(item, count))
                    .orElseGet(() -> new ItemStack(fallback, count));
        }
    }
}
