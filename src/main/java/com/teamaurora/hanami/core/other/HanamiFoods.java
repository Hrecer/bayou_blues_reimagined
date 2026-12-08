package com.teamaurora.hanami.core.other;

import com.teamaurora.fruitful.core.registry.FruitfulEffects;
import com.teamaurora.hanami.core.registry.HanamiEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

/**
 * 食物数值照 1.16 {@code HanamiFoods}（方案 §5.3）。
 *
 * <p>山樱桃汁原给「滋养 nourishing」，该效果已删除并入 Fruitful「维持 sustaining」
 * （D14 / §5.12）：行为等价、时长不变（1200t=60s），仅换效果引用。
 */
public final class HanamiFoods {

    private HanamiFoods() {}

    public static final FoodProperties CHERRIES = new FoodProperties.Builder()
            .nutrition(4).saturationMod(0.6F).build();

    public static final FoodProperties CHERRY_JUICE = new FoodProperties.Builder()
            .nutrition(2).saturationMod(0.1F)
            .effect(() -> new MobEffectInstance(FruitfulEffects.SUSTAINING.get(), 1200, 0, false, false, true), 1.0F)
            .alwaysEat().build();

    public static final FoodProperties CHERRY_KOMBUCHA = new FoodProperties.Builder()
            .nutrition(2).saturationMod(0.1F).alwaysEat().build();

    public static final FoodProperties CHERRY_PIE = new FoodProperties.Builder()
            .nutrition(9).saturationMod(0.3F)
            .effect(() -> new MobEffectInstance(HanamiEffects.UNSALUTARY.get(), 800, 0, false, false, true), 1.0F)
            .build();
}
