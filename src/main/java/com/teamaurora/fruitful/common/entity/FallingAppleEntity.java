package com.teamaurora.fruitful.common.entity;

import com.teamaurora.fruitful.core.registry.FruitfulEntities;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class FallingAppleEntity extends ThrowableItemProjectile {
    public FallingAppleEntity(EntityType<? extends FallingAppleEntity> type, Level level) {
        super(type, level);
    }

    public FallingAppleEntity(Level level, double x, double y, double z) {
        super(FruitfulEntities.FALLING_APPLE.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.APPLE;
    }

    @Override
    protected float getGravity() {
        return 0.05F;
    }

    private ParticleOptions getParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.APPLE));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            ParticleOptions particle = this.getParticle();
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0, 0.1, 0.0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity entity = hitResult.getEntity();
        entity.hurt(this.damageSources().fallingBlock(this), (float) (2.0 * (1.0 + this.getDeltaMovement().length())));
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        // Performance only: the guaranteed apple comes from the leaf's popResource, so the entity
        // must never spawn a second ItemEntity (no R slow-landing item, no smash-bury either).
        if (!this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
