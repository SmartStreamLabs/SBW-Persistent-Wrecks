package com.smartstreamlabs.sbwpersistentwrecks.neoforge;

import com.smartstreamlabs.sbwpersistentwrecks.client.SbwpwConfigScreen;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.List;

final class NeoForgeSbwpwClientExtensions {
    private NeoForgeSbwpwClientExtensions() {
    }

    static void registerConfigScreen(ModContainer modContainer) {
        IConfigScreenFactory factory = (container, parent) -> createConfigScreen(parent);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, factory);
    }

    private static Screen createConfigScreen(Screen parent) {
        return new SbwpwConfigScreen(parent, configEntries(), NeoForgeSbwpwConfig.SPEC::save);
    }

    private static List<SbwpwConfigScreen.ConfigEntry> configEntries() {
        return List.of(
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "enabled", "Enabled", "Master switch for persistent wreck logic.", true, NeoForgeSbwpwConfig.ENABLED::get, NeoForgeSbwpwConfig.ENABLED::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "extendedBurnDurationSeconds", "Extended Burn Seconds", "Extra fire time after the white bar reaches zero.", 2400, 0, 86400, NeoForgeSbwpwConfig.EXTENDED_BURN_SECONDS::get, NeoForgeSbwpwConfig.EXTENDED_BURN_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "coolingDurationSeconds", "Cooling Seconds", "Light smoke time after the extra fire ends.", 120, 0, 86400, NeoForgeSbwpwConfig.COOLING_SECONDS::get, NeoForgeSbwpwConfig.COOLING_SECONDS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "keepCooledWrecks", "Keep Cooled Wrecks", "Keep wrecks after all fire and smoke finishes.", true, NeoForgeSbwpwConfig.KEEP_COOLED_WRECKS::get, NeoForgeSbwpwConfig.KEEP_COOLED_WRECKS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "cooledWreckLifetimeMinutes", "Cooled Lifetime Minutes", "How long cooled wrecks stay; zero is permanent.", 0, 0, 5256000, NeoForgeSbwpwConfig.COOLED_LIFETIME_MINUTES::get, NeoForgeSbwpwConfig.COOLED_LIFETIME_MINUTES::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "keepCollision", "Keep Collision", "Keep the wreck collision box active.", true, NeoForgeSbwpwConfig.KEEP_COLLISION::get, NeoForgeSbwpwConfig.KEEP_COLLISION::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "preventWreckMounting", "Prevent Mounting", "Stop players from entering destroyed wrecks.", true, NeoForgeSbwpwConfig.PREVENT_WRECK_MOUNTING::get, NeoForgeSbwpwConfig.PREVENT_WRECK_MOUNTING::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.GENERAL, "enableWreckDangerZones", "Danger Zones", "Burning wrecks lightly hurt entities touching them.", true, NeoForgeSbwpwConfig.ENABLE_WRECK_DANGER_ZONES::get, NeoForgeSbwpwConfig.ENABLE_WRECK_DANGER_ZONES::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.GENERAL, "wreckDangerDamage", "Danger Damage", "Base damage per pulse; tanks multiply it slightly.", 1.0D, 0.0D, 10.0D, NeoForgeSbwpwConfig.WRECK_DANGER_DAMAGE::get, NeoForgeSbwpwConfig.WRECK_DANGER_DAMAGE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "wreckDangerIntervalTicks", "Danger Interval", "Ticks between danger damage pulses.", 40, 1, 1200, NeoForgeSbwpwConfig.WRECK_DANGER_INTERVAL_TICKS::get, NeoForgeSbwpwConfig.WRECK_DANGER_INTERVAL_TICKS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "defuserMinDurationSeconds", "Defuser Min Seconds", "Fastest salvage channel time with the defuser.", 3, 1, 60, NeoForgeSbwpwConfig.DEFUSER_MIN_DURATION_SECONDS::get, NeoForgeSbwpwConfig.DEFUSER_MIN_DURATION_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.GENERAL, "defuserMaxDurationSeconds", "Defuser Max Seconds", "Slowest salvage channel time with the defuser.", 8, 1, 120, NeoForgeSbwpwConfig.DEFUSER_MAX_DURATION_SECONDS::get, NeoForgeSbwpwConfig.DEFUSER_MAX_DURATION_SECONDS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableExtendedFire", "Extended Fire", "Show flames during the extra burning phase.", true, NeoForgeSbwpwConfig.ENABLE_EXTENDED_FIRE::get, NeoForgeSbwpwConfig.ENABLE_EXTENDED_FIRE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableExtendedSmoke", "Extended Smoke", "Show the tall black smoke column.", true, NeoForgeSbwpwConfig.ENABLE_EXTENDED_SMOKE::get, NeoForgeSbwpwConfig.ENABLE_EXTENDED_SMOKE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableDistantSmokeBeacon", "Distant Smoke Beacon", "Subtle long-range smoke above large burning wrecks.", true, NeoForgeSbwpwConfig.ENABLE_DISTANT_SMOKE_BEACON::get, NeoForgeSbwpwConfig.ENABLE_DISTANT_SMOKE_BEACON::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "smokeBeaconDistance", "Beacon Distance", "Max blocks for distant smoke beacon particles.", 512, 0, 768, NeoForgeSbwpwConfig.SMOKE_BEACON_DISTANCE::get, NeoForgeSbwpwConfig.SMOKE_BEACON_DISTANCE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableCoolingSmoke", "Cooling Smoke", "Show lighter smoke while the wreck cools.", true, NeoForgeSbwpwConfig.ENABLE_COOLING_SMOKE::get, NeoForgeSbwpwConfig.ENABLE_COOLING_SMOKE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSparks", "Sparks", "Show embers and sparks around burning wrecks.", true, NeoForgeSbwpwConfig.ENABLE_SPARKS::get, NeoForgeSbwpwConfig.ENABLE_SPARKS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableBurningSounds", "Burning Sounds", "Play fire sounds near burning wrecks.", true, NeoForgeSbwpwConfig.ENABLE_BURNING_SOUNDS::get, NeoForgeSbwpwConfig.ENABLE_BURNING_SOUNDS::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "particleDensity", "Particle Density", "Multiplier for fire, smoke, and spark particles.", 1.0D, 0.0D, 10.0D, NeoForgeSbwpwConfig.PARTICLE_DENSITY::get, NeoForgeSbwpwConfig.PARTICLE_DENSITY::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "particleRenderDistance", "Particle Render Distance", "Max distance for wreck particles.", 512, 0, 512, NeoForgeSbwpwConfig.PARTICLE_RENDER_DISTANCE::get, NeoForgeSbwpwConfig.PARTICLE_RENDER_DISTANCE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "soundDistance", "Sound Distance", "Max distance for burning wreck sounds.", 64, 0, 512, NeoForgeSbwpwConfig.SOUND_DISTANCE::get, NeoForgeSbwpwConfig.SOUND_DISTANCE::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "igniteNearbyBlocks", "Ignite Nearby Blocks", "Allow burning wrecks to light nearby blocks.", false, NeoForgeSbwpwConfig.IGNITE_NEARBY_BLOCKS::get, NeoForgeSbwpwConfig.IGNITE_NEARBY_BLOCKS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableDefuserEffects", "Defuser Effects", "Show sound and particles while salvaging with the defuser.", true, NeoForgeSbwpwConfig.ENABLE_DEFUSER_EFFECTS::get, NeoForgeSbwpwConfig.ENABLE_DEFUSER_EFFECTS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSecondaryExplosions", "Secondary Explosions", "Allow burning wrecks to detonate remaining ammunition once.", true, NeoForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSIONS::get, NeoForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSIONS::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.EFFECTS, "enableSecondaryExplosionWarnings", "Explosion Warnings", "Warn nearby players when ammunition becomes unstable.", true, NeoForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSION_WARNINGS::get, NeoForgeSbwpwConfig.ENABLE_SECONDARY_EXPLOSION_WARNINGS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionWarningDistance", "Warning Distance", "Blocks for unstable ammunition warnings.", 28, 0, 128, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_WARNING_DISTANCE::get, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_WARNING_DISTANCE::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionChance", "Secondary Chance", "Base chance per wreck; tanks and ammo vehicles multiply it.", 0.12D, 0.0D, 1.0D, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_CHANCE::get, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_CHANCE::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionMinDelaySeconds", "Secondary Min Delay", "Minimum seconds before a secondary explosion can happen.", 20, 0, 86400, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_MIN_DELAY_SECONDS::get, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_MIN_DELAY_SECONDS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionMaxDelaySeconds", "Secondary Max Delay", "Maximum seconds before a secondary explosion can happen.", 240, 0, 86400, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_MAX_DELAY_SECONDS::get, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_MAX_DELAY_SECONDS::set),
                SbwpwConfigScreen.decimal(SbwpwConfigScreen.Category.EFFECTS, "secondaryExplosionPower", "Secondary Power", "Base explosion power; TNT is 4.0.", 2.0D, 0.0D, 10.0D, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_POWER::get, NeoForgeSbwpwConfig.SECONDARY_EXPLOSION_POWER::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "maximumPersistentWrecksPerDimension", "Max Wrecks Per Dimension", "Limit persistent wrecks in one dimension.", 250, 1, 10000, NeoForgeSbwpwConfig.MAX_PERSISTENT_PER_DIMENSION::get, NeoForgeSbwpwConfig.MAX_PERSISTENT_PER_DIMENSION::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "maximumBurningWrecksPerChunk", "Max Burning Per Chunk", "Limit active burning wreck effects per chunk.", 32, 1, 1024, NeoForgeSbwpwConfig.MAX_BURNING_PER_CHUNK::get, NeoForgeSbwpwConfig.MAX_BURNING_PER_CHUNK::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.PERFORMANCE, "reduceDistantEffects", "Reduce Distant Effects", "Lower particle load far away from the player.", true, NeoForgeSbwpwConfig.REDUCE_DISTANT_EFFECTS::get, NeoForgeSbwpwConfig.REDUCE_DISTANT_EFFECTS::set),
                SbwpwConfigScreen.integer(SbwpwConfigScreen.Category.PERFORMANCE, "cooledWreckCheckIntervalTicks", "Cooled Check Interval", "Tick interval for cooled wreck cleanup checks.", 200, 1, 72000, NeoForgeSbwpwConfig.COOLED_CHECK_INTERVAL::get, NeoForgeSbwpwConfig.COOLED_CHECK_INTERVAL::set),
                SbwpwConfigScreen.bool(SbwpwConfigScreen.Category.PERFORMANCE, "removeOldestWhenDimensionLimitIsReached", "Remove Oldest At Limit", "Delete the oldest wreck when the dimension limit is hit.", true, NeoForgeSbwpwConfig.REMOVE_OLDEST_WHEN_LIMIT_REACHED::get, NeoForgeSbwpwConfig.REMOVE_OLDEST_WHEN_LIMIT_REACHED::set)
        );
    }
}
