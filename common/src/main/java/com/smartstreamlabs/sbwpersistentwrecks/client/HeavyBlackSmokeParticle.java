package com.smartstreamlabs.sbwpersistentwrecks.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public final class HeavyBlackSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final float baseQuadSize;
    private final float baseShade;
    private final float maxAlpha;
    private final float spin;

    private HeavyBlackSmokeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.hasPhysics = false;
        this.gravity = -0.0035F;
        this.friction = 0.988F;
        this.lifetime = 190 + this.random.nextInt(110);
        this.xd = xSpeed + (this.random.nextDouble() - 0.5D) * 0.007D;
        this.yd = ySpeed + 0.040D + this.random.nextDouble() * 0.018D;
        this.zd = zSpeed + (this.random.nextDouble() - 0.5D) * 0.007D;
        this.baseQuadSize = 1.05F + this.random.nextFloat() * 0.70F;
        this.quadSize = this.baseQuadSize;
        this.maxAlpha = 0.58F + this.random.nextFloat() * 0.16F;
        this.baseShade = 0.055F + this.random.nextFloat() * 0.045F;
        this.roll = (float) (this.random.nextFloat() * Math.PI * 2.0D);
        this.oRoll = this.roll;
        this.spin = (this.random.nextFloat() - 0.5F) * 0.004F;

        this.setColor(this.baseShade, this.baseShade * 0.96F, this.baseShade * 0.88F);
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
        float fadeIn = Math.min(1.0F, progress / 0.14F);
        float fadeOut = Math.min(1.0F, (1.0F - progress) / 0.38F);
        this.alpha = this.maxAlpha * fadeIn * fadeOut;
        this.quadSize = this.baseQuadSize * (1.0F + progress * 2.95F);

        float shade = Math.min(0.26F, this.baseShade + progress * 0.12F);
        this.setColor(shade, shade * 0.97F, shade * 0.90F);

        this.xd *= 0.975D;
        this.zd *= 0.975D;
        this.yd += 0.00105D;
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
            return new HeavyBlackSmokeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
