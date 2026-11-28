package com.teamaurora.bayou_blues.common.potion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * "支援"（Supportive）效果：以自身为中心 10 格范围内按敌意关系互相增益。
 * <ul>
 *   <li>同类（动物→动物、怪物→怪物）→ 生命恢复；</li>
 *   <li>中立生物（狼/蜜蜂/铁傀儡等）或无法分类 → 力量；</li>
 *   <li>敌对（动物 vs 怪物）→ 抗性提升。</li>
 * </ul>
 * 移植自 1.16.5 {@code SupportiveEffect}，效果字段经官方映射确认：
 * {@code field_76428_l}=REGENERATION、{@code field_76420_g}=DAMAGE_BOOST、{@code field_76429_m}=DAMAGE_RESISTANCE。
 */
public class SupportiveEffect extends MobEffect {

    public SupportiveEffect() {
        super(MobEffectCategory.NEUTRAL, 8673962);
    }

    private static int getHostility(Entity entity) {
        // NeutralMob 必须先判：狼既是 NeutralMob 也是 Animal，上游即按中立处理
        if (entity instanceof NeutralMob) {
            return 1;
        }
        if (entity instanceof Animal) {
            return 0;
        }
        if (entity instanceof Monster) {
            return 2;
        }
        return 1;
    }

    private static int getHostilityBetween(Entity e1, Entity e2) {
        int hos1 = getHostility(e1);
        int hos2 = getHostility(e2);
        if (hos1 == 1 || hos2 == 1) {
            return 1;
        }
        if (hos1 == hos2) {
            return 0;
        }
        return 2;
    }

    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        BlockPos pos = livingEntity.blockPosition();
        AABB area = new AABB(pos.getX() - 10, pos.getY() - 10, pos.getZ() - 10,
                pos.getX() + 10, pos.getY() + 10, pos.getZ() + 10);
        List<Entity> entities = livingEntity.level().getEntities(livingEntity, area);
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity other)) {
                continue;
            }
            switch (getHostilityBetween(livingEntity, other)) {
                case 0 -> other.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, amplifier, false, true, true));
                case 1 -> other.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, amplifier, false, true, true));
                default -> other.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, amplifier, false, true, true));
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
