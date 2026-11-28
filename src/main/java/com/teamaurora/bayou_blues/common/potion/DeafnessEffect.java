package com.teamaurora.bayou_blues.common.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * "失聪"（Deafness）效果：让玩家听不见声音。
 *
 * <p>1.18 是空壳类（三方法全空，靠"别处"生效，但"别处"从未实现）。本移植版保留其
 * "标记型"性质——服务端不需要每 tick 逻辑，真正的静音在第 4 批由客户端 mixin
 * {@code SoundEngine.calculateVolume} 实现（读本效果的 presence 压音量）。
 *
 * <p>颜色改为棕色 {@code 0x7A5230}，对齐 18×18 耳朵图标（1.18 原为绿色 0x45B309，是占位色）。
 */
public class DeafnessEffect extends MobEffect {

    public DeafnessEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A5230);
    }
}
