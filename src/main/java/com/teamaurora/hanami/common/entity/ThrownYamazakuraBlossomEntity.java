package com.teamaurora.hanami.common.entity;

import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiItems;
import com.teamaurora.hanami.core.registry.HanamiParticles;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 投掷的山樱花：飞行累计 6 格后在精确坐标生成一朵非野生花瓣并消失；
 * 命中不造成伤害（onHit 不调 super）。
 */
public class ThrownYamazakuraBlossomEntity extends ThrowableItemProjectile {

    private double distance;

    public ThrownYamazakuraBlossomEntity(EntityType<? extends ThrownYamazakuraBlossomEntity> entityType, Level level) {
        super(entityType, level);
        this.distance = 0;
    }

    public ThrownYamazakuraBlossomEntity(Level level, LivingEntity thrower) {
        super(HanamiEntities.THROWN_YAMAZAKURA_BLOSSOM.get(), thrower, level);
        this.distance = 0;
    }

    public ThrownYamazakuraBlossomEntity(Level level, double x, double y, double z) {
        super(HanamiEntities.THROWN_YAMAZAKURA_BLOSSOM.get(), x, y, z, level);
        this.distance = 0;
    }

    @Override
    protected Item getDefaultItem() {
        return HanamiItems.YAMAZAKURA_FLOWER.get();
    }

    @Override
    public void tick() {
        Vec3 prevPos = this.position();
        super.tick();
        this.distance += this.position().distanceTo(prevPos);
        if (this.distance >= 6) {
            if (!this.level().isClientSide) {
                YamazakuraBlossomEntity blossom = new YamazakuraBlossomEntity(this.level(), this.getX(), this.getY(), this.getZ(), false);
                this.level().addFreshEntity(blossom);
            }
            this.discard();
        }
    }

    private ParticleOptions makeParticle() {
        return new ItemParticleOption(ParticleTypes.ITEM, this.getItem());
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            this.playSound(SoundEvents.WOOL_BREAK, 1.0F, 1.0F);

            ParticleOptions crumbs = this.makeParticle();
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(crumbs, this.getX(), this.getY(), this.getZ(),
                        getRandWithMagnitude(0.04), getRandWithMagnitude(0.04), getRandWithMagnitude(0.04));
            }

            ParticleOptions blossoms = HanamiParticles.BLOSSOM_PETAL.get();
            for (int i = 0; i < 16; ++i) {
                this.level().addParticle(blossoms, getParticleOffset(this.getX()), getParticleOffset(this.getY()), getParticleOffset(this.getZ()),
                        getRandWithMagnitude(0.05), getRandWithMagnitude(0.03), getRandWithMagnitude(0.05));
            }
        }
        super.handleEntityEvent(id);
    }

    private double getParticleOffset(double value) {
        return value + (this.level().random.nextDouble() * 0.2F) - 0.1F;
    }

    private double getRandWithMagnitude(double mag) {
        return (this.level().random.nextDouble() * 2 * mag) - mag;
    }

    @Override
    protected void onHit(HitResult result) {
        if (!this.level().isClientSide) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
