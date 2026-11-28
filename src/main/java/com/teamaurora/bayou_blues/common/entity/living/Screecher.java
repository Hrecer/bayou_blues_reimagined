package com.teamaurora.bayou_blues.common.entity.living;

import com.teamaurora.bayou_blues.core.registry.FlowerEffects;
import com.teamaurora.bayou_blues.core.registry.FlowerSoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import java.util.EnumSet;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 尖啸者：1.18 的敌对生物，绿身紫饰、头顶螺旋桨。核心行为是尖叫使附近玩家失聪。
 *
 * <p>AI 整体照抄 1.18，只按文档 §3.7 修正两处 bug：失聪范围对称（inflate 而非偏心 expandTowards）、
 * 尖叫动画优先于走路。
 */
public class Screecher extends PathfinderMob implements GeoEntity {

    public static final EntityDataAccessor<Boolean> IS_SCREECHING =
            SynchedEntityData.defineId(Screecher.class, EntityDataSerializers.BOOLEAN);

    /** 走路循环（尾巴 + 四肢），基础姿势叠加。 */
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("screecher.walking");
    /** 站立姿势（四肢归零的静态帧），用作 idle。 */
    private static final RawAnimation SETUP_ANIM = RawAnimation.begin().thenLoop("screecher.setup");
    /** 尖叫（尾巴 + 头 + 螺旋桨），播完停在末帧。 */
    private static final RawAnimation SCREECH_ANIM = RawAnimation.begin().thenPlayAndHold("screecher.screech");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int timeNextScreech = 0;

    public Screecher(EntityType<? extends Screecher> type, Level level) {
        super(type, level);
    }

    /** 转向速度 10°/tick → 20°/tick。尖叫者常原地转头，原版速度肉眼可见地发涩。 */
    @Override
    public int getHeadRotSpeed() {
        return 20;
    }

    public static AttributeSupplier.Builder createScreecherAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // 尖叫必须排在散步之前：GoalSelector 的数字越小优先级越高，
        // 否则 setFlags(MOVE) 也抢不过优先级更高的散步，表现为边走边叫、动画被打断。
        this.goalSelector.addGoal(1, new ScreechGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this, Screecher.class));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return FlowerSoundEvents.SCREECHER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FlowerSoundEvents.SCREECHER_DEATH.get();
    }

    protected SoundEvent getScreechSound() {
        return FlowerSoundEvents.SCREECHER_SCREECH.get();
    }

    @Override
    public float getSoundVolume() {
        return 1.0F;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_SCREECHING, false);
    }

    public boolean isScreeching() {
        return this.entityData.get(IS_SCREECHING);
    }

    public void setScreeching(boolean screeching) {
        this.entityData.set(IS_SCREECHING, screeching);
    }

    public boolean canScreech() {
        return this.timeNextScreech <= 0;
    }

    /**
     * 尖叫后 8 秒冷却（160 tick），1.18 上游是 30 秒（600 tick）。
     *
     * <p>上游数值不合理：{@code lastHurtByMob} 只在 100 tick（5 秒）内有效，目标最多维持约 7.5 秒，
     * 而冷却长达 30 秒——导致"打一下只能叫一次"。8 秒大于一次尖叫（3 秒）且与失聪时长（7 秒）
     * 接近无缝，持续性攻击即可周期性触发。
     */
    public void newScreechTime() {
        this.timeNextScreech = 160;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.isScreeching() && this.timeNextScreech > 0) {
            --this.timeNextScreech;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ScreechTime", this.timeNextScreech);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.timeNextScreech = tag.getInt("ScreechTime");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // 优先级：尖叫 > 走路 > 站立（setup 即四肢归位的静态姿势）。
        // 尖叫优先是文档 §3.7 修正 2。
        // 走路判定不用 state.isMoving()：它来自 WalkAnimationState 的平滑值（每 tick 只补 0.4），
        // 停下后会滞后约 0.2 秒才归零。改用本 tick 的真实位移速度，与移动严格同步。
        controllers.add(new AnimationController<>(this, "controller", 5, state -> {
            if (this.isScreeching()) {
                return state.setAndContinue(SCREECH_ANIM);
            }
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-6;
            return state.setAndContinue(moving ? WALK_ANIM : SETUP_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    /**
     * 核心行为：有目标且冷却就绪时尖叫，结束时对周围玩家施加失聪 140 tick。
     *
     * <p>时长 30 个 goal tick：{@code Mob.serverAiStep} 里 goal 每 2 tick 才推进一次
     * （{@code tickCount % 2}），所以 30 goal tick = <b>实际 60 tick = 3 秒</b>，
     * 与 {@code screecher.screech} 动画长度（3 秒）严格对齐。
     */
    private static class ScreechGoal extends Goal {

        private static final int SCREECH_TICKS = 30;

        private final Screecher screecher;
        private int screechTime;
        private boolean effectApplied;

        ScreechGoal(Screecher screecher) {
            this.screecher = screecher;
            // 抢占 MOVE + LOOK：尖叫时站定并盯着目标，不再边走边吼。
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.screecher.getTarget() != null && this.screecher.canScreech();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.screecher.getTarget();
            return target != null && target.isAlive() && this.screechTime < SCREECH_TICKS;
        }

        @Override
        public void start() {
            this.screecher.setScreeching(true);
            this.screecher.level().playSound(null, this.screecher, this.screecher.getScreechSound(),
                    SoundSource.NEUTRAL, 2.0F, this.screecher.getSoundVolume());
        }

        @Override
        public void stop() {
            this.screecher.setScreeching(false);
            this.screecher.newScreechTime();
            this.screechTime = 0;
            this.effectApplied = false;
        }

        @Override
        public void tick() {
            ++this.screechTime;
            LivingEntity target = this.screecher.getTarget();
            if (target != null) {
                this.screecher.getLookControl().setLookAt(target.getX(), target.getY(), target.getZ());
            }
            // 只在最后一 tick 触发一次：原来 40~59 tick 之间会每 tick 重复施加效果。
            if (this.screechTime >= SCREECH_TICKS && !this.effectApplied) {
                this.effectApplied = true;
                this.doScreechEffect();
            }
        }

        private void doScreechEffect() {
            // 对称范围：四周 + 上下各 10 格（1.18 用偏心 expandTowards(14)，已修正）。
            AABB box = this.screecher.getBoundingBox().inflate(10.0D);
            for (Player player : this.screecher.level().getEntitiesOfClass(Player.class, box)) {
                // visible=false 不冒药水粒子；showIcon=true 图标照常显示。
                player.forceAddEffect(new MobEffectInstance(FlowerEffects.DEAFNESS.get(), 140, 0, false, false, true), this.screecher);
            }
        }
    }
}
