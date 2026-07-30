package com.smartstreamlabs.sbwpersistentwrecks.forge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import com.smartstreamlabs.sbwpersistentwrecks.client.DistantWreckSmokeParticle;
import com.smartstreamlabs.sbwpersistentwrecks.client.ExtinguisherFoamParticle;
import com.smartstreamlabs.sbwpersistentwrecks.client.HeavyBlackSmokeParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ForgeSbwpwParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, SbwpwConstants.MOD_ID);
    private static final RegistryObject<SimpleParticleType> HEAVY_BLACK_SMOKE = PARTICLES.register("heavy_black_smoke", () -> new SimpleParticleType(false));
    private static final RegistryObject<SimpleParticleType> DISTANT_WRECK_SMOKE = PARTICLES.register("distant_wreck_smoke", () -> new SimpleParticleType(false));
    private static final RegistryObject<SimpleParticleType> EXTINGUISHER_FOAM = PARTICLES.register("extinguisher_foam", () -> new SimpleParticleType(false));

    private ForgeSbwpwParticles() {
    }

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
        SbwpwPlatform.setHeavySmokeParticle(HEAVY_BLACK_SMOKE);
        SbwpwPlatform.setDistantSmokeParticle(DISTANT_WRECK_SMOKE);
        SbwpwPlatform.setExtinguisherFoamParticle(EXTINGUISHER_FOAM);
        modBus.addListener(ForgeSbwpwParticles::registerParticleProviders);
    }

    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HEAVY_BLACK_SMOKE.get(), HeavyBlackSmokeParticle.Provider::new);
        event.registerSpriteSet(DISTANT_WRECK_SMOKE.get(), DistantWreckSmokeParticle.Provider::new);
        event.registerSpriteSet(EXTINGUISHER_FOAM.get(), ExtinguisherFoamParticle.Provider::new);
    }
}
