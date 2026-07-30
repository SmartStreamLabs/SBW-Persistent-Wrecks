package com.smartstreamlabs.sbwpersistentwrecks;

public interface SbwpwConfigView {
    boolean enabled();

    int extendedBurnDurationTicks();

    int coolingDurationTicks();

    boolean keepCooledWrecks();

    int cooledWreckLifetimeTicks();

    boolean keepCollision();

    boolean preventWreckMounting();

    boolean enableWreckDangerZones();

    double wreckDangerDamage();

    int wreckDangerIntervalTicks();

    int defuserMinDurationTicks();

    int defuserMaxDurationTicks();

    boolean enableExtendedFire();

    boolean enableExtendedSmoke();

    boolean enableDistantSmokeBeacon();

    int smokeBeaconDistance();

    boolean enableCoolingSmoke();

    boolean enableSparks();

    boolean enableBurningSounds();

    double particleDensity();

    int particleRenderDistance();

    int soundDistance();

    boolean igniteNearbyBlocks();

    boolean enableDefuserEffects();

    boolean enableSecondaryExplosions();

    boolean enableSecondaryExplosionWarnings();

    int secondaryExplosionWarningDistance();

    double secondaryExplosionChance();

    int secondaryExplosionMinDelayTicks();

    int secondaryExplosionMaxDelayTicks();

    double secondaryExplosionPower();

    int maximumPersistentWrecksPerDimension();

    int maximumBurningWrecksPerChunk();

    boolean reduceDistantEffects();

    int cooledWreckCheckIntervalTicks();

    boolean removeOldestWhenDimensionLimitIsReached();
}
