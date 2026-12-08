package com.teamaurora.hanami.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 空壳效果：1.16 三个效果都只覆写了空的 tick/apply/remove 方法，行为上就是纯占位。
 * 颜色与类别见方案 §5.3。
 */
public class HanamiMobEffect extends MobEffect {

    public HanamiMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
