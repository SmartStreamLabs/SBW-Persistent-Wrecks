package com.smartstreamlabs.sbwpersistentwrecks.neoforge;

import com.smartstreamlabs.sbwpersistentwrecks.SbwpwConstants;
import com.smartstreamlabs.sbwpersistentwrecks.SbwpwPlatform;
import com.smartstreamlabs.sbwpersistentwrecks.client.DistantWreckSmokeParticle;
import com.smartstreamlabs.sbwpersistentwrecks.client.ExtinguisherFoamParticle;
import com.smartstreamlabs.sbwpersistentwrecks.client.HeavyBlackSmokeParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgeSbwpwParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, SbwpwConstants.MOD_ID);
    private static final DeferredHolder<ParticleType<?>, SimpleParticleType> HEAVY_BLACK_SMOKE = PARTICLES.register("heavy_black_smoke", () -> new SimpleParticleType(false));
    private static final DeferredHolder<ParticleType<?>, SimpleParticleType> DISTANT_WRECK_SMOKE = PARTICLES.register("distant_wreck_smoke", () -> new SimpleParticleType(false));
    private static final DeferredHolder<ParticleType<?>, SimpleParticleType> EXTINGUISHER_FOAM = PARTICLES.register("extinguisher_foam", () -> new SimpleParticleType(false));

    private NeoForgeSbwpwParticles() {
    }

    public static void register(IEventBus modBus) {
        PARTICLES.register(modBus);
        SbwpwPlatform.setHeavySmokeParticle(HEAVY_BLACK_SMOKE);
        SbwpwPlatform.setDistantSmokeParticle(DISTANT_WRECK_SMOKE);
        SbwpwPlatform.setExtinguisherFoamParticle(EXTINGUISHER_FOAM);
        modBus.addListener(NeoForgeSbwpwParticles::registerParticleProviders);
    }

    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HEAVY_BLACK_SMOKE.get(), HeavyBlackSmokeParticle.Provider::new);
        event.registerSpriteSet(DISTANT_WRECK_SMOKE.get(), DistantWreckSmokeParticle.Provider::new);
        event.registerSpriteSet(EXTINGUISHER_FOAM.get(), ExtinguisherFoamParticle.Provider::new);
    }
}
