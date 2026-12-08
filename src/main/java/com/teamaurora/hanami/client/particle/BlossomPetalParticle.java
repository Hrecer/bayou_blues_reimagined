package com.teamaurora.hanami.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * 花瓣碎屑粒子（不透明 sheet，随寿命轮播帧）。寿命 20~39、quadSize×1.1，
 * {@code getLightColor} 照搬返回 240（§3.15）。
 */
public class BlossomPetalParticle extends TextureSheetParticle {

    protected final SpriteSet animatedSprite;

    public BlossomPetalParticle(SpriteSet animatedSprite, ClientLevel level, double x, double y, double z,
                                double motionX, double motionY, double motionZ) {
        super(level, x, y, z, motionX, motionY, motionZ);
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;
        this.roll = (float) Math.random() * ((float) Math.PI * 2F);
        this.animatedSprite = animatedSprite;
        this.lifetime = this.random.nextInt(20) + 20;
        this.quadSize *= 1.1F;
        this.setSpriteFromAge(animatedSprite);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.oRoll = this.roll;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.xd, this.yd, this.zd);
            this.yd -= 0.006F;
            this.yd = Math.max(this.yd, -0.25F);
        }
        this.setSpriteFromAge(this.animatedSprite);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet animatedSprite;

        public Factory(SpriteSet animatedSprite) {
            this.animatedSprite = animatedSprite;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new BlossomPetalParticle(this.animatedSprite, level, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }
}
