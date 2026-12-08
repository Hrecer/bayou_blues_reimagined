package com.teamaurora.hanami.common.entity;

import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiItems;
import com.teamaurora.hanami.core.registry.HanamiParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.NonNullList;

import java.util.List;

/**
 * 飘落的山樱花：不参与常规生命/伤害流程（isAlive=false），自带年龄、风飘与碰撞碎裂判定。
 * 行为逐条照 1.16 {@code YamazakuraBlossomEntity}（方案 §5.2）。
 */
public class YamazakuraBlossomEntity extends LivingEntity {

    private static final EntityDataAccessor<Boolean> WILD = SynchedEntityData.defineId(YamazakuraBlossomEntity.class, EntityDataSerializers.BOOLEAN);

    private boolean playedSound;
    private int age;
    private double movCheck;
    private double movCheck1;
    private double movCheck2;
    private double movCheck3;

    public YamazakuraBlossomEntity(EntityType<? extends YamazakuraBlossomEntity> type, Level level) {
        super(type, level);
        this.age = 0;
    }

    public YamazakuraBlossomEntity(Level level, double x, double y, double z, boolean wild) {
        this(HanamiEntities.YAMAZAKURA_BLOSSOM.get(), level);
        this.setHealth(1);
        this.setWild(wild);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setNoGravity(true);
        if (wild) {
            this.yBodyRotO = this.random.nextFloat() * 360.0F;
            this.yBodyRot = this.random.nextFloat() * 360.0F;
        } else {
            this.yBodyRotO = 180.0F;
            this.yBodyRot = 180.0F;
        }
        this.setYRot(180.0F);
        this.movCheck = 0.0F;
        this.movCheck1 = 0.0F;
        this.movCheck2 = 0.0F;
        this.movCheck3 = 0.0F;
        this.playedSound = wild;
        this.age = 0;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(WILD, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Wild", this.getWild());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setWild(tag.getBoolean("Wild"));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.age >= 5 && this.movCheck3 == this.getY()) {
            if (!this.getWild()) this.playHurtSound(this.damageSources().generic());
            this.spawnPetalBurst();
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }

        this.movCheck3 = this.movCheck2;
        this.movCheck2 = this.movCheck1;
        this.movCheck1 = this.movCheck;
        this.movCheck = this.getY();

        if (this.getWild()) {
            this.yBodyRot = this.yBodyRotO = this.yBodyRotO + 3.0F;
        } else {
            this.yBodyRot = this.yBodyRotO = 180.0F;
        }
        this.setYRot(180.0F);
        this.yRotO = 180.0F;

        this.age++;
        if (this.age >= 3600) {
            this.level().broadcastEntityEvent(this, (byte) 3);
            if (!this.getWild()) this.playHurtSound(this.damageSources().generic());
            this.discard();
        }

        if (this.getWild()) {
            if (this.level().getMoonBrightness() == 1.0F) {
                this.setDeltaMovement(0, Math.max(-0.025F, this.getDeltaMovement().y - 0.1F), -0.15F);
            } else {
                this.setDeltaMovement(0, Math.max(-0.025F, this.getDeltaMovement().y - 0.1F), -0.085F);
            }
        } else {
            this.setDeltaMovement(0, Math.max(-0.0375, this.getDeltaMovement().y - 0.1F), 0);
        }

        if (this.isBlockBlockingPath() || this.isEntityBlockingPath() || this.isSpecialBlockBlockingPath()) {
            if (!this.getWild()) this.playHurtSound(this.damageSources().generic());
            this.spawnPetalBurst();
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }

        if (!this.level().isClientSide) {
            List<AbstractArrow> arrows = this.level().getEntitiesOfClass(AbstractArrow.class, this.getBoundingBox().inflate(0.3D),
                    arrow -> arrow.isAlive() && arrow.getDeltaMovement().lengthSqr() > 1.0E-5D);
            if (!arrows.isEmpty()) {
                for (AbstractArrow arrow : arrows) {
                    arrow.discard();
                }
                this.spawnPetalBurst();
                Block.popResource(this.level(), this.blockPosition(), new ItemStack(HanamiItems.YAMAZAKURA_FLOWER.get()));
                this.playHurtSound(this.damageSources().generic());
                this.level().broadcastEntityEvent(this, (byte) 3);
                this.discard();
            }
        }

        this.removeAllEffects();
        this.clearFire();

        if (!this.playedSound) {
            this.playSound(SoundEvents.WOOL_BREAK, 1.0F, 1.0F);
            this.playedSound = true;
        }
    }

    private void spawnPetalBurst() {
        ParticleOptions blossoms = HanamiParticles.BLOSSOM_PETAL.get();
        for (int i = 0; i < 16; ++i) {
            this.level().addParticle(blossoms, getParticleOffset(this.getX()), getParticleOffset(this.getY()), getParticleOffset(this.getZ()),
                    getRandWithMagnitude(0.05), getRandWithMagnitude(0.03), getRandWithMagnitude(0.05));
        }
    }

    @Override
    public boolean skipAttackInteraction(Entity entity) {
        this.spawnPetalBurst();
        ParticleOptions crumbs = this.makeParticle();
        for (int i = 0; i < 8; ++i) {
            this.level().addParticle(crumbs, getParticleOffset(this.getX()), getParticleOffset(this.getY()), getParticleOffset(this.getZ()),
                    getRandWithMagnitude(0.04), getRandWithMagnitude(0.04), getRandWithMagnitude(0.04));
        }
        if (!this.level().isClientSide) {
            if (entity instanceof Player player) {
                if (!player.getAbilities().instabuild) {
                    Block.popResource(this.level(), this.blockPosition(), new ItemStack(HanamiItems.YAMAZAKURA_FLOWER.get()));
                }
            } else {
                Block.popResource(this.level(), this.blockPosition(), new ItemStack(HanamiItems.YAMAZAKURA_FLOWER.get()));
            }
        }
        this.playHurtSound(this.damageSources().generic());
        this.discard();
        return true;
    }

    @Override
    public void die(DamageSource damageSource) {
        this.spawnPetalBurst();
        this.discard();
    }

    private ParticleOptions makeParticle() {
        ItemStack stack = new ItemStack(HanamiItems.YAMAZAKURA_FLOWER.get());
        return stack.isEmpty() ? ParticleTypes.ITEM_SNOWBALL : new ItemParticleOption(ParticleTypes.ITEM, stack);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            this.spawnPetalBurst();
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WOOL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOL_BREAK;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height;
    }

    @Override
    public void move(MoverType type, Vec3 pos) {
        super.move(type, pos);
        if (type == MoverType.PISTON) {
            this.playHurtSound(this.damageSources().generic());
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }

    @Override
    public boolean isAlive() {
        return false;
    }

    /** 1.16 {@code isMovementNoisy()} 返回 false（不脚步声）；1.20.1 无同名方法，置空 step sound 等价。 */
    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {}

    @Override
    public ItemStack getPickedResult(HitResult target) {
        return new ItemStack(HanamiItems.YAMAZAKURA_FLOWER.get());
    }

    private double getParticleOffset(double value) {
        return value + (this.level().random.nextDouble() * 0.2F) - 0.1F;
    }

    private double getRandWithMagnitude(double mag) {
        return (this.level().random.nextDouble() * 2 * mag) - mag;
    }

    private boolean isBlockBlockingPath() {
        Vec3 eyePos = this.position().add(0, 0, -0.5F);
        BlockHitResult hit = this.level().clip(new ClipContext(eyePos, eyePos.add(this.getDeltaMovement()),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, this));
        return hit.getType() != HitResult.Type.MISS;
    }

    private boolean isSpecialBlockBlockingPath() {
        BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
        return this.level().getBlockState(pos).is(Blocks.END_PORTAL_FRAME) || this.level().getBlockState(pos.above()).is(Blocks.LILY_PAD);
    }

    private boolean isEntityBlockingPath() {
        AABB clusterBB = this.getBoundingBox().move(0.0F, -0.01F, 0.0F);
        List<Entity> entitiesAbove = this.level().getEntities((Entity) null, clusterBB);
        for (Entity entity : entitiesAbove) {
            if (!entity.isPassenger() && !(entity instanceof YamazakuraBlossomEntity || entity instanceof ItemEntity
                    || entity instanceof ThrownPotion || entity instanceof ThrownYamazakuraBlossomEntity)
                    && entity.getPistonPushReaction() != PushReaction.IGNORE) {
                return true;
            }
        }
        return false;
    }

    public void setWild(boolean wild) {
        this.entityData.set(WILD, wild);
    }

    public boolean getWild() {
        return this.entityData.get(WILD);
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public MobType getMobType() {
        return MobType.ILLAGER;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected float getWaterSlowDown() {
        return 0;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean startRiding(Entity entity, boolean force) {
        return false;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return NonNullList.withSize(4, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {}

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 1.0D);
    }
}
