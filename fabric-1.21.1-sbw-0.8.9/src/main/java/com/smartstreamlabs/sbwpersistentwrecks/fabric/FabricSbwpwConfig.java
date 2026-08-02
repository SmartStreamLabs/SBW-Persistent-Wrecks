package com.smartstreamlabs.sbwpersistentwrecks.fabric;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConfigView;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class FabricSbwpwConfig implements SbwpwConfigView {
    public static final FabricSbwpwConfig INSTANCE = new FabricSbwpwConfig();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.IntValue EXTENDED_BURN_SECONDS;
    public static final ModConfigSpec.IntValue COOLING_SECONDS;
    public static final ModConfigSpec.BooleanValue KEEP_COOLED_WRECKS;
    public static final ModConfigSpec.IntValue COOLED_LIFETIME_MINUTES;
    public static final ModConfigSpec.BooleanValue KEEP_COLLISION;
    public static final ModConfigSpec.BooleanValue PREVENT_WRECK_MOUNTING;
    public static final ModConfigSpec.BooleanValue ENABLE_WRECK_DANGER_ZONES;
    public static final ModConfigSpec.DoubleValue WRECK_DANGER_DAMAGE;
    public static final ModConfigSpec.IntValue WRECK_DANGER_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue DEFUSER_MIN_DURATION_SECONDS;
    public static final ModConfigSpec.IntValue DEFUSER_MAX_DURATION_SECONDS;
    public static final ModConfigSpec.BooleanValue ENABLE_EXTENDED_FIRE;
    public static final ModConfigSpec.BooleanValue ENABLE_EXTENDED_SMOKE;
    public static final ModConfigSpec.BooleanValue ENABLE_DISTANT_SMOKE_BEACON;
    public static final ModConfigSpec.IntValue SMOKE_BEACON_DISTANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_COOLING_SMOKE;
    public static final ModConfigSpec.BooleanValue ENABLE_SPARKS;
    public static final ModConfigSpec.BooleanValue ENABLE_BURNING_SOUNDS;
    public static final ModConfigSpec.DoubleValue PARTICLE_DENSITY;
    public static final ModConfigSpec.IntValue PARTICLE_RENDER_DISTANCE;
    public static final ModConfigSpec.IntValue SOUND_DISTANCE;
    public static final ModConfigSpec.BooleanValue IGNITE_NEARBY_BLOCKS;
    public static final ModConfigSpec.BooleanValue ENABLE_DEFUSER_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_SECONDARY_EXPLOSIONS;
    public static final ModConfigSpec.BooleanValue ENABLE_SECONDARY_EXPLOSION_WARNINGS;
    public static final ModConfigSpec.IntValue SECONDARY_EXPLOSION_WARNING_DISTANCE;
    public static final ModConfigSpec.DoubleValue SECONDARY_EXPLOSION_CHANCE;
    public static final ModConfigSpec.IntValue SECONDARY_EXPLOSION_MIN_DELAY_SECONDS;
    public static final ModConfigSpec.IntValue SECONDARY_EXPLOSION_MAX_DELAY_SECONDS;
    public static final ModConfigSpec.DoubleValue SECONDARY_EXPLOSION_POWER;
    public static final ModConfigSpec.IntValue MAX_PERSISTENT_PER_DIMENSION;
    public static final ModConfigSpec.IntValue MAX_BURNING_PER_CHUNK;
    public static final ModConfigSpec.BooleanValue REDUCE_DISTANT_EFFECTS;
    public static final ModConfigSpec.IntValue COOLED_CHECK_INTERVAL;
    public static final ModConfigSpec.BooleanValue REMOVE_OLDEST_WHEN_LIMIT_REACHED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("general");
        ENABLED = builder.define("enabled", true);
        EXTENDED_BURN_SECONDS = builder.comment("Extra burning time after the original white bar reaches zero.").defineInRange("extendedBurnDurationSeconds", 2400, 0, 86400);
        COOLING_SECONDS = builder.comment("Light smoke period after the additional fire ends.").defineInRange("coolingDurationSeconds", 120, 0, 86400);
        KEEP_COOLED_WRECKS = builder.define("keepCooledWrecks", true);
        COOLED_LIFETIME_MINUTES = builder.comment("Zero means permanent.").defineInRange("cooledWreckLifetimeMinutes", 0, 0, 5256000);
        KEEP_COLLISION = builder.define("keepCollision", true);
        PREVENT_WRECK_MOUNTING = builder.define("preventWreckMounting", true);
        ENABLE_WRECK_DANGER_ZONES = builder.comment("Burning wrecks lightly hurt entities standing on or inside them.").define("enableWreckDangerZones", true);
        WRECK_DANGER_DAMAGE = builder.comment("Base damage in health points per danger tick. Tanks multiply this slightly.").defineInRange("wreckDangerDamage", 1.0D, 0.0D, 10.0D);
        WRECK_DANGER_INTERVAL_TICKS = builder.comment("Ticks between danger-zone damage pulses. 20 ticks is one second.").defineInRange("wreckDangerIntervalTicks", 40, 1, 1200);
        DEFUSER_MIN_DURATION_SECONDS = builder.comment("Fastest wreck removal channel with the Superb Warfare defuser.").defineInRange("defuserMinDurationSeconds", 3, 1, 60);
        DEFUSER_MAX_DURATION_SECONDS = builder.comment("Slowest wreck removal channel with the Superb Warfare defuser. Heavy wrecks use more of this range.").defineInRange("defuserMaxDurationSeconds", 8, 1, 120);
        builder.pop();
        builder.push("effects");
        ENABLE_EXTENDED_FIRE = builder.define("enableExtendedFire", true);
        ENABLE_EXTENDED_SMOKE = builder.define("enableExtendedSmoke", true);
        ENABLE_DISTANT_SMOKE_BEACON = builder.comment("Show a subtle long-range black smoke marker above large burning wrecks.").define("enableDistantSmokeBeacon", true);
        SMOKE_BEACON_DISTANCE = builder.comment("Max distance in blocks for distant smoke beacon particles.").defineInRange("smokeBeaconDistance", 512, 0, 768);
        ENABLE_COOLING_SMOKE = builder.define("enableCoolingSmoke", true);
        ENABLE_SPARKS = builder.define("enableSparks", true);
        ENABLE_BURNING_SOUNDS = builder.define("enableBurningSounds", true);
        PARTICLE_DENSITY = builder.defineInRange("particleDensity", 1.0D, 0.0D, 10.0D);
        PARTICLE_RENDER_DISTANCE = builder.defineInRange("particleRenderDistance", 512, 0, 512);
        SOUND_DISTANCE = builder.defineInRange("soundDistance", 64, 0, 512);
        IGNITE_NEARBY_BLOCKS = builder.define("igniteNearbyBlocks", false);
        ENABLE_DEFUSER_EFFECTS = builder.comment("Show sound and particles while salvaging with the defuser. The actionbar progress remains visible.").define("enableDefuserEffects", true);
        ENABLE_SECONDARY_EXPLOSIONS = builder.comment("Burning wrecks can occasionally detonate remaining ammunition once.").define("enableSecondaryExplosions", true);
        ENABLE_SECONDARY_EXPLOSION_WARNINGS = builder.comment("Warn nearby players when a burning wreck has armed ammunition.").define("enableSecondaryExplosionWarnings", true);
        SECONDARY_EXPLOSION_WARNING_DISTANCE = builder.comment("Distance in blocks for unstable ammunition actionbar warnings and crackle sounds.").defineInRange("secondaryExplosionWarningDistance", 28, 0, 128);
        SECONDARY_EXPLOSION_CHANCE = builder.comment("Base chance per wreck. Heavy ammo vehicles multiply this internally.").defineInRange("secondaryExplosionChance", 0.12D, 0.0D, 1.0D);
        SECONDARY_EXPLOSION_MIN_DELAY_SECONDS = builder.comment("Minimum delay after the extended burning phase starts.").defineInRange("secondaryExplosionMinDelaySeconds", 20, 0, 86400);
        SECONDARY_EXPLOSION_MAX_DELAY_SECONDS = builder.comment("Maximum delay after the extended burning phase starts.").defineInRange("secondaryExplosionMaxDelaySeconds", 240, 0, 86400);
        SECONDARY_EXPLOSION_POWER = builder.comment("Base explosion power. TNT is 4.0; this defaults lower.").defineInRange("secondaryExplosionPower", 2.0D, 0.0D, 10.0D);
        builder.pop();
        builder.push("performance");
        MAX_PERSISTENT_PER_DIMENSION = builder.defineInRange("maximumPersistentWrecksPerDimension", 250, 1, 10000);
        MAX_BURNING_PER_CHUNK = builder.defineInRange("maximumBurningWrecksPerChunk", 32, 1, 1024);
        REDUCE_DISTANT_EFFECTS = builder.define("reduceDistantEffects", true);
        COOLED_CHECK_INTERVAL = builder.defineInRange("cooledWreckCheckIntervalTicks", 200, 1, 72000);
        REMOVE_OLDEST_WHEN_LIMIT_REACHED = builder.define("removeOldestWhenDimensionLimitIsReached", true);
        builder.pop();
        SPEC = builder.build();
    }

    private FabricSbwpwConfig() {
    }

    @Override public boolean enabled() { return ENABLED.get(); }
    @Override public int extendedBurnDurationTicks() { return EXTENDED_BURN_SECONDS.get() * 20; }
    @Override public int coolingDurationTicks() { return COOLING_SECONDS.get() * 20; }
    @Override public boolean keepCooledWrecks() { return KEEP_COOLED_WRECKS.get(); }
    @Override public int cooledWreckLifetimeTicks() { return COOLED_LIFETIME_MINUTES.get() * 1200; }
    @Override public boolean keepCollision() { return KEEP_COLLISION.get(); }
    @Override public boolean preventWreckMounting() { return PREVENT_WRECK_MOUNTING.get(); }
    @Override public boolean enableWreckDangerZones() { return ENABLE_WRECK_DANGER_ZONES.get(); }
    @Override public double wreckDangerDamage() { return WRECK_DANGER_DAMAGE.get(); }
    @Override public int wreckDangerIntervalTicks() { return WRECK_DANGER_INTERVAL_TICKS.get(); }
    @Override public int defuserMinDurationTicks() { return DEFUSER_MIN_DURATION_SECONDS.get() * 20; }
    @Override public int defuserMaxDurationTicks() { return DEFUSER_MAX_DURATION_SECONDS.get() * 20; }
    @Override public boolean enableExtendedFire() { return ENABLE_EXTENDED_FIRE.get(); }
    @Override public boolean enableExtendedSmoke() { return ENABLE_EXTENDED_SMOKE.get(); }
    @Override public boolean enableDistantSmokeBeacon() { return ENABLE_DISTANT_SMOKE_BEACON.get(); }
    @Override public int smokeBeaconDistance() { return SMOKE_BEACON_DISTANCE.get(); }
    @Override public boolean enableCoolingSmoke() { return ENABLE_COOLING_SMOKE.get(); }
    @Override public boolean enableSparks() { return ENABLE_SPARKS.get(); }
    @Override public boolean enableBurningSounds() { return ENABLE_BURNING_SOUNDS.get(); }
    @Override public double particleDensity() { return PARTICLE_DENSITY.get(); }
    @Override public int particleRenderDistance() { return PARTICLE_RENDER_DISTANCE.get(); }
    @Override public int soundDistance() { return SOUND_DISTANCE.get(); }
    @Override public boolean igniteNearbyBlocks() { return IGNITE_NEARBY_BLOCKS.get(); }
    @Override public boolean enableDefuserEffects() { return ENABLE_DEFUSER_EFFECTS.get(); }
    @Override public boolean enableSecondaryExplosions() { return ENABLE_SECONDARY_EXPLOSIONS.get(); }
    @Override public boolean enableSecondaryExplosionWarnings() { return ENABLE_SECONDARY_EXPLOSION_WARNINGS.get(); }
    @Override public int secondaryExplosionWarningDistance() { return SECONDARY_EXPLOSION_WARNING_DISTANCE.get(); }
    @Override public double secondaryExplosionChance() { return SECONDARY_EXPLOSION_CHANCE.get(); }
    @Override public int secondaryExplosionMinDelayTicks() { return SECONDARY_EXPLOSION_MIN_DELAY_SECONDS.get() * 20; }
    @Override public int secondaryExplosionMaxDelayTicks() { return SECONDARY_EXPLOSION_MAX_DELAY_SECONDS.get() * 20; }
    @Override public double secondaryExplosionPower() { return SECONDARY_EXPLOSION_POWER.get(); }
    @Override public int maximumPersistentWrecksPerDimension() { return MAX_PERSISTENT_PER_DIMENSION.get(); }
    @Override public int maximumBurningWrecksPerChunk() { return MAX_BURNING_PER_CHUNK.get(); }
    @Override public boolean reduceDistantEffects() { return REDUCE_DISTANT_EFFECTS.get(); }
    @Override public int cooledWreckCheckIntervalTicks() { return COOLED_CHECK_INTERVAL.get(); }
    @Override public boolean removeOldestWhenDimensionLimitIsReached() { return REMOVE_OLDEST_WHEN_LIMIT_REACHED.get(); }
}
