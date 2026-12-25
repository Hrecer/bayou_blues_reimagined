package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity;
import com.teamaurora.bayou_blues.common.item.FlowerBoatItem;
import com.teamaurora.bayou_blues.common.item.CoffeeDrinkItem;
import com.teamaurora.bayou_blues.common.item.ContainerFoodItem;
import com.teamaurora.bayou_blues.common.item.LavenderTeaItem;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 物品注册表。P3 起加入船物品，P4 加入花相关物品。
 */
public class FlowerItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BayouBlues.MOD_ID);

    // ── P3：船 ────────────────────────────────────────────────────────
    public static final RegistryObject<Item> JACARANDA_BOAT = createItem("jacaranda_boat",
            () -> new FlowerBoatItem<>(FlowerEntities.JACARANDA_BOAT, FlowerBoatEntity::new, new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> REDBUD_BOAT = createItem("redbud_boat",
            () -> new FlowerBoatItem<>(FlowerEntities.REDBUD_BOAT, FlowerBoatEntity::new, new Item.Properties().stacksTo(1)));

    // ── P4：花相关物品 ────────────────────────────────────────────────
    public static final RegistryObject<Item> LAVENDER = createItem("lavender",
            () -> new net.minecraft.world.item.BlockItem(FlowerBlocks.LAVENDER.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAVENDER_BLOSSOMS = createItem("lavender_blossoms",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LAVENDER_SALAD = createItem("lavender_salad",
            () -> new ContainerFoodItem(new Item.Properties().food(Foods.LAVENDER_SALAD).stacksTo(1), () -> Items.BOWL));
    public static final RegistryObject<Item> LAVENDER_TEA = createItem("lavender_tea",
            () -> new LavenderTeaItem(new Item.Properties().food(Foods.LAVENDER_TEA).stacksTo(16)));
    public static final RegistryObject<Item> SUNFLOWER_SEEDS = createItem("sunflower_seeds",
            () -> new Item(new Item.Properties().food(Foods.SUNFLOWER_SEEDS)));

    // ── P11：配套物品 ────────────────────────────────────────────────
    /** 菊苣根：破坏菊苣群落掉落，食物（饱食度 2）。1.18 原文 {@code nutrition(2)} 无饱和度。 */
    public static final RegistryObject<Item> CHICORY_ROOTS = createItem("chicory_roots",
            () -> new Item(new Item.Properties().food(Foods.CHICORY_ROOTS)));
    /** 粉色花瓣：破坏开花紫荆树叶掉落，用于合成粉色花瓣地毯。 */
    public static final RegistryObject<Item> PINK_BLOSSOMS = createItem("pink_blossoms",
            () -> new Item(new Item.Properties()));

    // ── Screecher 子项目：尾巴 + 刷怪蛋 ────────────────────────────────
    /** 尖啸者之尾：击杀尖啸者约 50% 掉落，用于酿造失聪药水。 */
    public static final RegistryObject<Item> SCREECHER_TAIL = createItem("screecher_tail",
            () -> new Item(new Item.Properties()));
    /** 尖啸者刷怪蛋：主色绿 0x74A837、副色紫 0xB76CCB（照 1.18）。 */
    public static final RegistryObject<Item> SCREECHER_SPAWN_EGG = createItem("screecher_spawn_egg",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(FlowerEntities.SCREECHER, 0x74A837, 0xB76CCB,
                    new Item.Properties()));

    // ── 咖啡子系统 ────────────────────────────────────────────────
    // 12 张贴图全部来自 1.18 上游遗留；4 张方块图曾被作者删除，已从 Git 恢复。
    /** 咖啡种子：种植用，也是咖啡灌木未熟时的掉落物。<b>必须是 ItemNameBlockItem 才能右键种下</b>。 */
    public static final RegistryObject<Item> COFFEE_SEEDS = createItem("coffee_seeds",
            () -> new net.minecraft.world.item.ItemNameBlockItem(FlowerBlocks.COFFEE_SHRUB.get(),
                    new Item.Properties()));
    /** 生咖啡豆：成熟灌木掉落 2–3 个，可烘焙也可直接种植（同原版胡萝卜/马铃薯的写法）。 */
    public static final RegistryObject<Item> COFFEE_BEANS = createItem("coffee_beans",
            () -> new net.minecraft.world.item.ItemNameBlockItem(FlowerBlocks.COFFEE_SHRUB.get(),
                    new Item.Properties().food(Foods.COFFEE_BEANS)));
    /** 烘焙咖啡豆：熔炉/烟熏炉/营火产物，可研磨也可吃。 */
    public static final RegistryObject<Item> ROASTED_COFFEE_BEANS = createItem("roasted_coffee_beans",
            () -> new Item(new Item.Properties().food(Foods.ROASTED_COFFEE_BEANS)));
    /** 咖啡粉：烘焙豆经砧板研磨。 */
    public static final RegistryObject<Item> GROUND_COFFEE = createItem("ground_coffee",
            () -> new Item(new Item.Properties()));
    /** 咖啡：速度 I 90s，返还玻璃瓶。 */
    public static final RegistryObject<Item> COFFEE = createItem("coffee",
            () -> new CoffeeDrinkItem(new Item.Properties().food(Foods.COFFEE).stacksTo(16),
                    new CoffeeDrinkItem.EffectSpec(() -> net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
                            1800, 0)));
    /** 拿铁：速度 I 90s + 营养 4，返还玻璃瓶。 */
    public static final RegistryObject<Item> LATTE = createItem("latte",
            () -> new CoffeeDrinkItem(new Item.Properties().food(Foods.LATTE).stacksTo(16),
                    new CoffeeDrinkItem.EffectSpec(() -> net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
                            1800, 0)));
    /** 菊苣粉：菊苣根经砧板研磨。 */
    public static final RegistryObject<Item> GROUND_CHICORY = createItem("ground_chicory",
            () -> new Item(new Item.Properties()));
    /**
     * 菊苣咖啡：三者中最强 —— 速度 I + 抗性提升 I + 生命恢复 I，120s。
     * 成本也更高（菊苣根必须先用骨粉催成群落才掉）。
     */
    public static final RegistryObject<Item> CHICORY_COFFEE = createItem("chicory_coffee",
            () -> new CoffeeDrinkItem(new Item.Properties().food(Foods.CHICORY_COFFEE).stacksTo(16),
                    new CoffeeDrinkItem.EffectSpec(() -> net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
                            2400, 0),
                    new CoffeeDrinkItem.EffectSpec(() -> net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,
                            2400, 0),
                    new CoffeeDrinkItem.EffectSpec(() -> net.minecraft.world.effect.MobEffects.REGENERATION,
                            2400, 0)));

    public static RegistryObject<Item> createItem(String name, Supplier<? extends Item> supplier) {
        return ITEMS.register(name, supplier);
    }

    public static final class Foods {
        public static final FoodProperties LAVENDER_SALAD = new FoodProperties.Builder()
                .nutrition(6).saturationMod(0.5F).build();
        public static final FoodProperties LAVENDER_TEA = new FoodProperties.Builder()
                .nutrition(0).saturationMod(0.0F).alwaysEat().build();
        public static final FoodProperties SUNFLOWER_SEEDS = new FoodProperties.Builder()
                .nutrition(2).saturationMod(0.1F).fast().build();
        /** 1.18 原文只有 {@code nutrition(2)}，没有 saturationMod。 */
        public static final FoodProperties CHICORY_ROOTS = new FoodProperties.Builder()
                .nutrition(2).build();

        // ── 咖啡子系统 ────────────────────────────────────────────────
        /** 生咖啡豆：不好吃，主要价值是"能直接种"。 */
        public static final FoodProperties COFFEE_BEANS = new FoodProperties.Builder()
                .nutrition(1).saturationMod(0.1F).build();
        /** 烘焙咖啡豆：烤过就能吃了，但仍是原料。 */
        public static final FoodProperties ROASTED_COFFEE_BEANS = new FoodProperties.Builder()
                .nutrition(2).saturationMod(0.2F).build();
        /** 咖啡：0 营养，靠效果取胜，可一直喝（同薰衣草茶）。 */
        public static final FoodProperties COFFEE = new FoodProperties.Builder()
                .nutrition(0).saturationMod(0.0F).alwaysEat().build();
        /** 拿铁：牛奶带来营养 4/0.6。 */
        public static final FoodProperties LATTE = new FoodProperties.Builder()
                .nutrition(4).saturationMod(0.6F).alwaysEat().build();
        /** 菊苣咖啡：营养介于咖啡与拿铁之间。 */
        public static final FoodProperties CHICORY_COFFEE = new FoodProperties.Builder()
                .nutrition(2).saturationMod(0.3F).alwaysEat().build();
    }
}
