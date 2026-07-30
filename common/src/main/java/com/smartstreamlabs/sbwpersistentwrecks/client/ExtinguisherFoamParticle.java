package com.smartstreamlabs.sbwpersistentwrecks.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class ExtinguisherFoamParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseQuadSize;
    private final float maxAlpha;
    private final float spin;

    private ExtinguisherFoamParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.hasPhysics = true;
        this.gravity = 0.055F;
        this.friction = 0.865F;
        this.lifetime = 16 + this.random.nextInt(14);
        this.xd = xSpeed + (this.random.nextDouble() - 0.5D) * 0.018D;
        this.yd = ySpeed + (this.random.nextDouble() - 0.5D) * 0.018D;
        this.zd = zSpeed + (this.random.nextDouble() - 0.5D) * 0.018D;
        this.baseQuadSize = 0.16F + this.random.nextFloat() * 0.13F;
        this.quadSize = this.baseQuadSize;
        this.maxAlpha = 0.72F + this.random.nextFloat() * 0.20F;
        this.roll = (float) (this.random.nextFloat() * Math.PI * 2.0D);
        this.oRoll = this.roll;
        this.spin = (this.random.nextFloat() - 0.5F) * 0.18F;
        float shade = 0.82F + this.random.nextFloat() * 0.16F;
        this.setColor(shade, shade, Math.min(1.0F, shade + 0.04F));
        this.alpha = this.maxAlpha;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) {
            return;
        }

        float progress = this.age / (float) this.lifetime;
        float fadeOut = Math.min(1.0F, (1.0F - progress) / 0.42F);
        this.alpha = this.maxAlpha * fadeOut;
        this.quadSize = this.baseQuadSize * (1.0F + progress * 1.35F);
        this.oRoll = this.roll;
        this.roll += this.spin;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new ExtinguisherFoamParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
