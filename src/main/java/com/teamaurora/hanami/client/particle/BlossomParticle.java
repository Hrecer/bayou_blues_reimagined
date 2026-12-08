package com.teamaurora.hanami.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * 飘落花瓣粒子（透明 sheet）。寿命 60~89、quadSize×2.1、末 30t 淡出，
 * {@code getLightColor} 照搬返回 240（= 1.20.1 {@code FULL_BLOCK}，两版同值同义，§3.15）。
 */
public class BlossomParticle extends TextureSheetParticle {

    protected final SpriteSet animatedSprite;
    private final float rotSpeed;

    public BlossomParticle(SpriteSet animatedSprite, ClientLevel level, double x, double y, double z, double wind) {
        super(level, x, y, z);
        this.roll = (float) Math.random() * ((float) Math.PI * 2F);
        this.animatedSprite = animatedSprite;
        this.lifetime = this.random.nextInt(30) + 60;
        this.rotSpeed = ((float) Math.random() - 0.5F) * 0.05F;
        this.quadSize *= 2.1F;
        this.zd = -wind;
        this.pickSprite(animatedSprite);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.xd, this.yd, this.zd);
            this.yd -= 0.002F;
            this.yd = Math.max(this.yd, -0.1F);
            this.oRoll = this.roll;
            if (!this.onGround) {
                this.roll += (float) Math.PI * this.rotSpeed * 1.6F;
            } else {
                this.yd = 0.0D;
            }
        }
        this.alpha = this.age >= this.lifetime - 30 ? ((float) this.lifetime - (float) this.age) / 30 : 1.0F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new BlossomParticle(this.spriteSet, level, x, y, z, xSpeed);
        }
    }
}
