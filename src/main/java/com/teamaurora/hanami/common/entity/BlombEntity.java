package com.teamaurora.hanami.common.entity;

import com.teamaurora.hanami.common.block.BlombBlock;
import com.teamaurora.hanami.core.registry.HanamiEffects;
import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 花瓣炸弹实体：自写 fuse/tick（不调 {@code super.tick()}），爆炸时只对实体施加击退
 * 并点燃附近的 TNT/花瓣炸弹，不破坏方块。
 *
 * <p>1.16 → 1.20.1：{@code TNTEntity}→{@link PrimedTnt}（无 life 字段，Hanami 本就自有 fuse）；
 * {@code Explosion.getSeenPercent} 为 static；{@code SEntityVelocityPacket}→
 * {@link ClientboundSetEntityMotionPacket}；{@code remove()}→{@code discard()}。
 */
public class BlombEntity extends PrimedTnt {
    private static final EntityDataAccessor<Integer> FUSE = SynchedEntityData.defineId(BlombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POWER = SynchedEntityData.defineId(BlombEntity.class, EntityDataSerializers.FLOAT);

    private int fuse = 80;

    public BlombEntity(EntityType<? extends BlombEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public BlombEntity(Level level, double x, double y, double z) {
        this(HanamiEntities.BLOMB.get(), level);
        this.setPos(x, y, z);
        double angle = level.random.nextDouble() * (double) ((float) Math.PI * 2F);
        this.setDeltaMovement(-Math.sin(angle) * 0.02D, 0.2F, -Math.cos(angle) * 0.02D);
        this.setFuse(80);
        this.setPower(1.0F);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FUSE, 80);
        this.entityData.define(POWER, 1.0F);
    }

    @Override
    public void tick() {
        boolean toYeet = false;
        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.04D, 0.0D));
        }

        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7D, -0.5D, 0.7D));
        }

        --this.fuse;
        if (this.fuse <= 0) {
            this.discard();
            toYeet = true;
        } else {
            this.updateInWaterStateAndDoFluidPushing();
            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
        if (toYeet) {
            this.yeet();
        }
    }

    public void yeet() {
        for (int i = 0; i < 128; ++i) {
            this.level().addParticle(HanamiParticles.BLOSSOM_PETAL.get(),
                    this.getParticleOffset(this.getX()), this.getParticleOffset(this.getY()), this.getParticleOffset(this.getZ()),
                    this.getRandWithMagnitude(0.25), this.getRandWithMagnitude(0.25), this.getRandWithMagnitude(0.25));
        }
        if (this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(0.0625), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS,
                    4.0F, (1.0F + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2F) * 0.7F);
        } else {
            double radius = 5.0D;
            Vec3 center = this.position();
            AABB explosionBB = this.getBoundingBox().inflate(radius);
            List<Entity> entities = this.level().getEntities(this, explosionBB, e -> true);

            if (!entities.isEmpty()) {
                for (Entity entity : entities) {
                    if (entity == this || entity.ignoreExplosion()) {
                        continue;
                    }
                    double distRatio = Math.sqrt(entity.distanceToSqr(center)) / radius;
                    if (distRatio > 1.0D) {
                        continue;
                    }
                    double dx = entity.getX() - center.x;
                    double dy = (entity instanceof PrimedTnt ? entity.getY() : entity.getEyeY()) - center.y;
                    double dz = entity.getZ() - center.z;
                    double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (len == 0.0D) {
                        continue;
                    }
                    dx /= len;
                    dy /= len;
                    dz /= len;
                    double seen = Explosion.getSeenPercent(center, entity);
                    double power = (1.0D - distRatio) * seen;
                    if (entity instanceof LivingEntity living) {
                        power = ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, power);
                    }
                    double yeetPower = power * (double) this.getPower() * (Math.sqrt(18) / Math.sqrt(11));
                    if (entity instanceof LivingEntity living && living.hasEffect(HanamiEffects.INSTABILITY.get())) {
                        yeetPower *= Math.sqrt(living.getEffect(HanamiEffects.INSTABILITY.get()).getAmplifier() + 2);
                    }
                    double lateralBoost = 2.5D;
                    entity.push(yeetPower * dx * lateralBoost, yeetPower * dy, yeetPower * dz * lateralBoost);
                    if (entity instanceof ServerPlayer player) {
                        player.connection.send(new ClientboundSetEntityMotionPacket(entity));
                    }
                }
            }
            this.igniteNearbyExplosives();
        }
    }

    private void igniteNearbyExplosives() {
        float radius = 4.0F;
        Explosion token = new Explosion(this.level(), null, null, null, this.getX(), this.getY(0.0625), this.getZ(), radius, false, Explosion.BlockInteraction.KEEP);
        Set<BlockPos> toBlow = new HashSet<>();

        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                        double d0 = j / 15.0F * 2.0F - 1.0F;
                        double d1 = k / 15.0F * 2.0F - 1.0F;
                        double d2 = l / 15.0F * 2.0F - 1.0F;
                        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                        d0 /= d3;
                        d1 /= d3;
                        d2 /= d3;
                        float f = radius * (0.7F + this.level().random.nextFloat() * 0.6F);
                        double d4 = this.getX();
                        double d6 = this.getY(0.0625);
                        double d8 = this.getZ();

                        for (float f1 = 0.3F; f > 0.0F; f -= 0.22500001F) {
                            BlockPos pos = BlockPos.containing(d4, d6, d8);
                            BlockState state = this.level().getBlockState(pos);
                            FluidState fluid = this.level().getFluidState(pos);
                            Optional<Float> resistance = this.getBlockExplosionResistance(state, pos, fluid, token);
                            if (resistance.isPresent()) {
                                f -= (resistance.get() + 0.3F) * 0.3F;
                            }
                            if (f > 0.0F) {
                                toBlow.add(pos);
                            }
                            d4 += d0 * 0.3F;
                            d6 += d1 * 0.3F;
                            d8 += d2 * 0.3F;
                        }
                    }
                }
            }
        }

        for (BlockPos pos : toBlow) {
            BlockState state = this.level().getBlockState(pos);
            if (state.getBlock() instanceof TntBlock || state.getBlock() instanceof BlombBlock) {
                state.onBlockExploded(this.level(), pos, token);
            }
        }
    }

    private Optional<Float> getBlockExplosionResistance(BlockState state, BlockPos pos, FluidState fluid, Explosion explosion) {
        return state.isAir() && fluid.isEmpty()
                ? Optional.empty()
                : Optional.of(Math.max(
                        state.getBlock().getExplosionResistance(),
                        fluid.getExplosionResistance()));
    }

    private double getParticleOffset(double value) {
        return value + this.level().random.nextDouble() - 0.5F;
    }

    private double getRandWithMagnitude(double mag) {
        return this.level().random.nextDouble() * 2 * mag - mag;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("Fuse", (short) this.getFuse());
        tag.putFloat("Power", this.getPower());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setFuse(tag.getShort("Fuse"));
        this.setPower(tag.getFloat("Power"));
    }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.0F;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FUSE.equals(key)) {
            this.fuse = this.getFuseDataManager();
        }
    }

    public int getFuseDataManager() {
        return this.entityData.get(FUSE);
    }

    @Override
    public int getFuse() {
        return this.fuse;
    }

    @Override
    public void setFuse(int fuse) {
        this.fuse = fuse;
        this.entityData.set(FUSE, fuse);
    }

    public void setPower(float power) {
        this.entityData.set(POWER, power);
    }

    public float getPower() {
        return this.entityData.get(POWER);
    }
}
