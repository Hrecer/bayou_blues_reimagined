package com.teamaurora.hanami.core.registry;

import com.teamaurora.bayou_blues.common.potion.PotionMixingBrewingRecipe;
import com.teamaurora.hanami.common.potion.HanamiMobEffect;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 两个效果（均为空壳）+ 三瓶药水。药水酿造配方在 H4。
 * 颜色/类别照 1.16（方案 §5.3）。
 *
 * <p><b>注意：原「滋养 nourishing」已删除（合并方案 D14 / §5.12）。</b>它与 Fruitful 的
 * 「维持 sustaining」可观测行为完全一致（吃东西额外回饥饿），属重复种类；已整体并入
 * {@code FruitfulEffects.SUSTAINING}，山樱桃汁 / 黑森林蛋糕改指向维持，图标沿用维持的苹果。
 */
public class HanamiEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Hanami.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, Hanami.MOD_ID);

    public static final RegistryObject<MobEffect> INSTABILITY = EFFECTS.register("instability",
            () -> new HanamiMobEffect(MobEffectCategory.NEUTRAL, 0xDEC685));
    public static final RegistryObject<MobEffect> UNSALUTARY = EFFECTS.register("unsalutary",
            () -> new HanamiMobEffect(MobEffectCategory.HARMFUL, 0xB4D17D));

    public static final RegistryObject<Potion> INSTABILITY_POTION = POTIONS.register("instability",
            () -> new Potion(new net.minecraft.world.effect.MobEffectInstance(INSTABILITY.get(), 1800)));
    public static final RegistryObject<Potion> INSTABILITY_STRONG = POTIONS.register("instability_strong",
            () -> new Potion(new net.minecraft.world.effect.MobEffectInstance(INSTABILITY.get(), 900, 1)));
    public static final RegistryObject<Potion> INSTABILITY_LONG = POTIONS.register("instability_long",
            () -> new Potion(new net.minecraft.world.effect.MobEffectInstance(INSTABILITY.get(), 4800)));

    /** 粗制 + 炸弹 → 普通；+萤石 → 强化；+红石 → 延长（§4.2）。 */
    public static void registerBrewingRecipes() {
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(Potions.AWKWARD,
                HanamiBlocks.BLOMB.get().asItem(), INSTABILITY_POTION.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(INSTABILITY_POTION.get(),
                Items.GLOWSTONE_DUST, INSTABILITY_STRONG.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(INSTABILITY_POTION.get(),
                Items.REDSTONE, INSTABILITY_LONG.get()));
    }
}
