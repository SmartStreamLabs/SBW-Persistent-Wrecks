package com.smartstreamlabs.sbwpersistentwrecks;

import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

public final class SbwpwPlatform {
    private static SbwpwConfigView config;
    private static Supplier<SimpleParticleType> heavySmokeParticle = () -> ParticleTypes.LARGE_SMOKE;
    private static Supplier<SimpleParticleType> distantSmokeParticle = () -> ParticleTypes.LARGE_SMOKE;
    private static Supplier<SimpleParticleType> extinguisherFoamParticle = () -> ParticleTypes.POOF;

    private SbwpwPlatform() {
    }

    public static void setConfig(SbwpwConfigView view) {
        config = view;
    }

    public static SbwpwConfigView config() {
        if (config == null) {
            throw new IllegalStateException("SBWPW config has not been initialized");
        }
        return config;
    }

    public static void setHeavySmokeParticle(Supplier<SimpleParticleType> particle) {
        heavySmokeParticle = particle;
    }

    public static SimpleParticleType heavySmokeParticle() {
        return heavySmokeParticle.get();
    }

    public static void setDistantSmokeParticle(Supplier<SimpleParticleType> particle) {
        distantSmokeParticle = particle;
    }

    public static SimpleParticleType distantSmokeParticle() {
        return distantSmokeParticle.get();
    }

    public static void setExtinguisherFoamParticle(Supplier<SimpleParticleType> particle) {
        extinguisherFoamParticle = particle;
    }

    public static SimpleParticleType extinguisherFoamParticle() {
        return extinguisherFoamParticle.get();
    }
}
