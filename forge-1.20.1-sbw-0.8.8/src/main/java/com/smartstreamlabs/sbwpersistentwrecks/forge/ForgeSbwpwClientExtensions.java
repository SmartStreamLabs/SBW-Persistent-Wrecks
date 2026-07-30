package com.smartstreamlabs.sbwpersistentwrecks.forge;

import com.smartstreamlabs.sbwpersistentwrecks.client.SbwpwConfigScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

import java.util.List;

final class ForgeSbwpwClientExtensions {
    private ForgeSbwpwClientExtensions() {
    }

    static void registerConfigScreen() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> createConfigScreen(parent)));
    }

    private static Screen createConfigScreen(Screen parent) {
        return new SbwpwConfigScreen(parent, configEntries(), ForgeSbwpwConfig.SPEC::save);
    }

    private static List<SbwpwConfigScreen.ConfigEntry> configEntries() {
        return List.of(
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "enabled", "Enabled", "Master switch for persistent wreck logic.", true, ForgeSbwpwConfig.ENABLED::get, ForgeSbwpwConfig.ENABLED::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "extendedBurnDurationSeconds", "Extended Burn Seconds", "Extra fire time after the white bar reaches zero.", 2400, 0, 86400, ForgeSbwpwConfig.EXTENDED_BURN_SECONDS::get, ForgeSbwpwConfig.EXTENDED_BURN_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "coolingDurationSeconds", "Cooling Seconds", "Light smoke time after the extra fire ends.", 120, 0, 86400, ForgeSbwpwConfig.COOLING_SECONDS::get, ForgeSbwpwConfig.COOLING_SECONDS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "keepCooledWrecks", "Keep Cooled Wrecks", "Keep wrecks after all fire and smoke finishes.", true, ForgeSbwpwConfig.KEEP_COOLED_WRECKS::get, ForgeSbwpwConfig.KEEP_COOLED_WRECKS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "cooledWreckLifetimeMinutes", "Cooled Lifetime Minutes", "How long cooled wrecks stay; zero is permanent.", 0, 0, 5256000, ForgeSbwpwConfig.COOLED_LIFETIME_MINUTES::get, ForgeSbwpwConfig.COOLED_LIFETIME_MINUTES::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "keepCollision", "Keep Collision", "Keep the wreck collision box active.", true, ForgeSbwpwConfig.KEEP_COLLISION::get, ForgeSbwpwConfig.KEEP_COLLISION::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "preventWreckMounting", "Prevent Mounting", "Stop players from entering destroyed wrecks.", true, ForgeSbwpwConfig.PREVENT_WRECK_MOUNTING::get, ForgeSbwpwConfig.PREVENT_WRECK_MOUNTING::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "enableWreckDangerZones", "Danger Zones", "Burning wrecks lightly hurt entities touching them.", true, ForgeSbwpwConfig.ENABLE_WRECK_DANGER_ZONES::get, ForgeSbwpwConfig.ENABLE_WRECK_DANGER_ZONES::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.GENERAL, "wreckDangerDamage", "Danger Damage", "Base damage per pulse; tanks multiply it slightly.", 1.0D, 0.0D, 10.0D, ForgeSbwpwConfig.WRECK_DANGER_DAMAGE::get, ForgeSbwpwConfig.WRECK_DANGER_DAMAGE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "wreckDangerIntervalTicks", "Danger Interval", "Ticks between danger damage pulses.", 40, 1, 1200, ForgeSbwpwConfig.WRECK_DANGER_INTERVAL_TICKS::get, ForgeSbwpwConfig.WRECK_DANGER_INTERVAL_TICKS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "defuserMinDurationSeconds", "Defuser Min Seconds", "Fastest salvage channel time with the defuser.", 3, 1, 60, ForgeSbwpwConfig.DEFUSER_MIN_DURATION_SECONDS::get, ForgeSbwpwConfig.DEFUSER_MIN_DURATION_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "defuserMaxDurationSeconds", "Defuser Max Seconds", "Slowest salvage channel time with the defuser.", 8, 1, 120, ForgeSbwpwConfig.DEFUSER_MAX_DURATION_SECONDS::get, ForgeSbwpwConfig.DEFUSER_MAX_DURATION_SECONDS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableExtendedFire", "Extended Fire", "Show flames during the extra burning phase.", true, ForgeSbwpwConfig.ENABLE_EXTENDED_FIRE::get, ForgeSbwpwConfig.ENABLE_EXTENDED_FIRE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableExtendedSmoke", "Extended Smoke", "Show the tall black smoke column.", true, ForgeSbwpwConfig.ENABLE_EXTENDED_SMOKE::get, ForgeSbwpwConfig.ENABLE_EXTENDED_SMOKE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableDistantSmokeBeacon", "Distant Smoke Beacon", "Subtle long-range smoke above large burning wrecks.", true, ForgeSbwpwConfig.ENABLE_DISTANT_SMOKE_BEACON::get, ForgeSbwpwConfig.ENABLE_DISTANT_SMOKE_BEACON::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "smokeBeaconDistance", "Beacon Distance", "Max blocks for distant smoke beacon particles.", 512, 0, 768, ForgeSbwpwConfig.SMOKE_BEACON_DISTANCE::get, ForgeSbwpwConfig.SMOKE_BEACON_DISTANCE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableCoolingSmoke", "Cooling Smoke", "Show lighter smoke while the wreck cools.", true, ForgeSbwpwConfig.ENABLE_COOLING_SMOKE::get, ForgeSbwpwConfig.ENABLE_COOLING_SMOKE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSparks", "Sparks", "Show embers and sparks around burning wrecks.", true, ForgeSbwpwConfig.ENABLE_SPARKS::get, ForgeSbwpwConfig.ENABLE_SPARKS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableBurningSounds", "Burning Sounds", "Play fire sounds near burning wrecks.", true, ForgeSbwpwConfig.ENABLE_BURNING_SOUNDS::get, ForgeSbwpwConfig.ENABLE_BURNING_SOUNDS::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "particleDensity", "Particle Density", "Multiplier for fire, smoke, and spark particles.", 1.0D, 0.0D, 10.0D, ForgeSbwpwConfig.PARTICLE_DENSITY::get, ForgeSbwpwConfig.PARTICLE_DENSITY::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "particleRenderDistance", "Particle Render Distance", "Max distance for wreck particles.", 512, 0, 512, ForgeSbwpwConfig.PARTICLE_RENDER_DISTANCE::get, ForgeSbwpwConfig.PARTICLE_RENDER_DISTANCE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "soundDistance", "Sound Distance", "Max distance for burning wreck sounds.", 64, 0, 512, ForgeSbwpwConfig.SOUND_DISTANCE::get, ForgeSbwpwConfig.SOUND_DISTANCE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "igniteNearbyBlocks", "Ignite Nearby Blocks", "Allow burning wrecks to light nearby blocks.", false, ForgeSbwpwConfig.IGNITE_NEARBY_BLOCKS::get, ForgeSbwpwConfig.IGNITE_NEARBY_BLOCKS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableDefuserEffects", "Defuser Effects", "Show sound and particles while salvaging with the defuser.", true, ForgeSbwpwConfig.ENABLE_DEFUSER_EFFECTS::get, ForgeSbwpwConfig.ENABLE_DEFUSER_EFFECTS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSecondaryExplosions", "Secondary Explosions", "Allow burning wrecks to detonate remaining ammunition once.", true, ForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSIONS::get, ForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSIONS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSecondaryExplosionWarnings", "Explosion Warnings", "Warn nearby players when ammunition becomes unstable.", true, ForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSION_WARNINGS::get, ForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSION_WARNINGS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionWarningDistance", "Warning Distance", "Blocks for unstable ammunition warnings.", 28, 0, 128, ForgeSbwpwConfig.SECONDARY_EXPLOSION_WARNING_DISTANCE::get, ForgeSbwpwConfig.SECONDARY_EXPLOSION_WARNING_DISTANCE::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionChance", "Secondary Chance", "Base chance per wreck; tanks and ammo vehicles multiply it.", 0.12D, 0.0D, 1.0D, ForgeSbwpwConfig.SECONDARY_EXPLOSION_CHANCE::get, ForgeSbwpwConfig.SECONDARY_EXPLOSION_CHANCE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionMinDelaySeconds", "Secondary Min Delay", "Minimum seconds before a secondary explosion can happen.", 20, 0, 86400, ForgeSbwpwConfig.SECONDARY_EXPLOSION_MIN_DELAY_SECONDS::get, ForgeSbwpwConfig.SECONDARY_EXPLOSION_MIN_DELAY_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionMaxDelaySeconds", "Secondary Max Delay", "Maximum seconds before a secondary explosion can happen.", 240, 0, 86400, ForgeSbwpwConfig.SECONDARY_EXPLOSION_MAX_DELAY_SECONDS::get, ForgeSbwpwConfig.SECONDARY_EXPLOSION_MAX_DELAY_SECONDS::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionPower", "Secondary Power", "Base explosion power; TNT is 4.0.", 2.0D, 0.0D, 10.0D, ForgeSbwpwConfig.SECONDARY_EXPLOSION_POWER::get, ForgeSbwpwConfig.SECONDARY_EXPLOSION_POWER::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "maximumPersistentWrecksPerDimension", "Max Wrecks Per Dimension", "Limit persistent wrecks in one dimension.", 250, 1, 10000, ForgeSbwpwConfig.MAX_PERSISTENT_PER_DIMENSION::get, ForgeSbwpwConfig.MAX_PERSISTENT_PER_DIMENSION::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "maximumBurningWrecksPerChunk", "Max Burning Per Chunk", "Limit active burning wreck effects per chunk.", 32, 1, 1024, ForgeSbwpwConfig.MAX_BURNING_PER_CHUNK::get, ForgeSbwpwConfig.MAX_BURNING_PER_CHUNK::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.PERFORMANCE, "reduceDistantEffects", "Reduce Distant Effects", "Lower particle load far away from the player.", true, ForgeSbwpwConfig.REDUCE_DISTANT_EFFECTS::get, ForgeSbwpwConfig.REDUCE_DISTANT_EFFECTS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "cooledWreckCheckIntervalTicks", "Cooled Check Interval", "Tick interval for cooled wreck cleanup checks.", 200, 1, 72000, ForgeSbwpwConfig.COOLED_CHECK_INTERVAL::get, ForgeSbwpwConfig.COOLED_CHECK_INTERVAL::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.PERFORMANCE, "removeOldestWhenDimensionLimitIsReached", "Remove Oldest At Limit", "Delete the oldest wreck when the dimension limit is hit.", true, ForgeSbwpwConfig.REMOVE_OLDEST_WHEN_LIMIT_REACHED::get, ForgeSbwpwConfig.REMOVE_OLDEST_WHEN_LIMIT_REACHED::set)
        );
    }
}
