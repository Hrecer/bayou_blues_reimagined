package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.potion.DeafnessEffect;
import com.teamaurora.bayou_blues.common.potion.PotionMixingBrewingRecipe;
import com.teamaurora.bayou_blues.common.potion.SupportiveEffect;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 状态效果与药水。只含"支援"（Supportive）——"衰亡"（Succumbing）属于 Better Badlands，
 * 已由主模组提供，独立模组不重复注册。
 */
public class FlowerEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, BayouBlues.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, BayouBlues.MOD_ID);

    public static final RegistryObject<MobEffect> SUPPORTIVE = EFFECTS.register("supportive", SupportiveEffect::new);

    public static final RegistryObject<Potion> SUPPORTIVE_NORMAL = POTIONS.register("supportive", () -> new Potion(new MobEffectInstance(SUPPORTIVE.get(), 1800)));
    public static final RegistryObject<Potion> SUPPORTIVE_LONG = POTIONS.register("supportive_long", () -> new Potion(new MobEffectInstance(SUPPORTIVE.get(), 3600)));
    public static final RegistryObject<Potion> SUPPORTIVE_STRONG = POTIONS.register("supportive_strong", () -> new Potion(new MobEffectInstance(SUPPORTIVE.get(), 864, 1)));

    // ── 失聪（Screecher 子项目）──────────────────────────────────────
    public static final RegistryObject<MobEffect> DEAFNESS = EFFECTS.register("deafness", DeafnessEffect::new);

    public static final RegistryObject<Potion> DEAFNESS_NORMAL = POTIONS.register("deafness", () -> new Potion(new MobEffectInstance(DEAFNESS.get(), 1800)));
    public static final RegistryObject<Potion> DEAFNESS_LONG = POTIONS.register("deafness_long", () -> new Potion(new MobEffectInstance(DEAFNESS.get(), 3600)));
    public static final RegistryObject<Potion> DEAFNESS_STRONG = POTIONS.register("deafness_strong", () -> new Potion(new MobEffectInstance(DEAFNESS.get(), 864, 1)));

    public static void registerBrewingRecipes() {
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(Potions.AWKWARD, FlowerItems.LAVENDER.get(), SUPPORTIVE_NORMAL.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(SUPPORTIVE_NORMAL.get(), Items.GLOWSTONE_DUST, SUPPORTIVE_STRONG.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(SUPPORTIVE_NORMAL.get(), Items.REDSTONE, SUPPORTIVE_LONG.get()));

        // 失聪：粗制 + 尖啸者之尾 → 失聪；+荧石 → II；+红石 → 延长（照 1.18）
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(Potions.AWKWARD, FlowerItems.SCREECHER_TAIL.get(), DEAFNESS_NORMAL.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(DEAFNESS_NORMAL.get(), Items.GLOWSTONE_DUST, DEAFNESS_STRONG.get()));
        BrewingRecipeRegistry.addRecipe(new PotionMixingBrewingRecipe(DEAFNESS_NORMAL.get(), Items.REDSTONE, DEAFNESS_LONG.get()));
    }
}
