package com.smartstreamlabs.sbwpersistentwrecks.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class DistantWreckSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseQuadSize;
    private final float baseShade;
    private final float maxAlpha;
    private final float spin;

    private DistantWreckSmokeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.hasPhysics = false;
        this.gravity = -0.0012F;
        this.friction = 0.982F;
        this.lifetime = 150 + this.random.nextInt(100);
        this.xd = xSpeed + (this.random.nextDouble() - 0.5D) * 0.018D;
        this.yd = ySpeed + 0.018D + this.random.nextDouble() * 0.012D;
        this.zd = zSpeed + (this.random.nextDouble() - 0.5D) * 0.018D;
        this.baseQuadSize = 1.45F + this.random.nextFloat() * 1.05F;
        this.quadSize = this.baseQuadSize;
        this.maxAlpha = 0.26F + this.random.nextFloat() * 0.16F;
        this.baseShade = 0.070F + this.random.nextFloat() * 0.070F;
        this.roll = (float) (this.random.nextFloat() * Math.PI * 2.0D);
        this.oRoll = this.roll;
        this.spin = (this.random.nextFloat() - 0.5F) * 0.003F;

        this.setColor(this.baseShade, this.baseShade * 0.98F, this.baseShade * 0.92F);
        this.alpha = 0.0F;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) {
            return;
        }

        float progress = this.age / (float) this.lifetime;
        float fadeIn = Math.min(1.0F, progress / 0.22F);
        float fadeOut = Math.min(1.0F, (1.0F - progress) / 0.48F);
        this.alpha = this.maxAlpha * fadeIn * fadeOut;
        this.quadSize = this.baseQuadSize * (1.0F + progress * 3.85F);

        float shade = Math.min(0.38F, this.baseShade + progress * 0.20F);
        this.setColor(shade, shade * 0.98F, shade * 0.92F);

        this.xd += (this.random.nextDouble() - 0.5D) * 0.0013D;
        this.zd += (this.random.nextDouble() - 0.5D) * 0.0013D;
        this.xd *= 0.988D;
        this.zd *= 0.988D;
        this.yd += 0.00038D;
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
            return new DistantWreckSmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
