package com.smartstreamlabs.sbwpersistentwrecks.fabric;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class FabricSbwpwParticles {
    public static final SimpleParticleType HEAVY_BLACK_SMOKE = FabricParticleTypes.simple(false);
    public static final SimpleParticleType DISTANT_WRECK_SMOKE = FabricParticleTypes.simple(false);
    public static final SimpleParticleType EXTINGUISHER_FOAM = FabricParticleTypes.simple(false);

    private FabricSbwpwParticles() {
    }

    static void register() {
        Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(SbwpwConstants.MOD_ID, "heavy_black_smoke"),
                HEAVY_BLACK_SMOKE);
        Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(SbwpwConstants.MOD_ID, "distant_wreck_smoke"),
                DISTANT_WRECK_SMOKE);
        Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                ResourceLocation.fromNamespaceAndPath(SbwpwConstants.MOD_ID, "extinguisher_foam"),
                EXTINGUISHER_FOAM);

        SbwpwPlatform.setHeavySmokeParticle(() -> HEAVY_BLACK_SMOKE);
        SbwpwPlatform.setDistantSmokeParticle(() -> DISTANT_WRECK_SMOKE);
        SbwpwPlatform.setExtinguisherFoamParticle(() -> EXTINGUISHER_FOAM);
    }
}
