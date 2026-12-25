package com.teamaurora.hanami.core.registry;

import com.teamaurora.bayou_blues.common.item.DrinkItem;
import com.teamaurora.bayou_blues.common.item.FlowerBoatItem;
import com.teamaurora.hanami.common.entity.HanamiBoatEntity;
import com.teamaurora.hanami.common.item.CherryKombuchaItem;
import com.teamaurora.hanami.common.item.YamazakuraFlowerItem;
import com.teamaurora.hanami.core.Hanami;
import com.teamaurora.hanami.core.other.HanamiFoods;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 独立物品。方块物品由 {@link HanamiBlocks} 注册；这里放非方块物品与"方块本体无物品"的蛋糕。
 * 声明顺序照 1.16 {@code HanamiItems} 字段顺序（创造页按注册顺序，§2.1）。
 *
 * <p>合并后：船复用泛型化宿主 {@link FlowerBoatItem}，果汁复用宿主 {@link DrinkItem}。
 */
public class HanamiItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Hanami.MOD_ID);

    // 船手动注册：Blueprint 曾把船放进原版运输栏，这里按 1.16 Hanami 的实际做法归本模组栏。
    public static final RegistryObject<Item> YAMAZAKURA_BOAT = ITEMS.register("yamazakura_boat",
            () -> new FlowerBoatItem<>(HanamiEntities.YAMAZAKURA_BOAT, HanamiBoatEntity::new, new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> YAMAZAKURA_CHERRIES = ITEMS.register("yamazakura_cherries",
            () -> new Item(new Item.Properties().food(HanamiFoods.CHERRIES)));

    public static final RegistryObject<Item> YAMAZAKURA_CHERRY_JUICE = ITEMS.register("yamazakura_cherry_juice",
            () -> new DrinkItem(new Item.Properties().food(HanamiFoods.CHERRY_JUICE).stacksTo(16)));

    public static final RegistryObject<Item> YAMAZAKURA_CHERRY_KOMBUCHA = ITEMS.register("yamazakura_cherry_kombucha",
            () -> new CherryKombuchaItem(new Item.Properties().food(HanamiFoods.CHERRY_KOMBUCHA).stacksTo(16)));

    public static final RegistryObject<Item> YAMAZAKURA_CHERRY_PIE = ITEMS.register("yamazakura_cherry_pie",
            () -> new Item(new Item.Properties().food(HanamiFoods.CHERRY_PIE)));

    public static final RegistryObject<Item> BLACK_FOREST_GATEAU = ITEMS.register("black_forest_gateau",
            () -> new BlockItem(HanamiBlocks.BLACK_FOREST_GATEAU.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> YAMAZAKURA_FLOWER = ITEMS.register("yamazakura_flower",
            () -> new YamazakuraFlowerItem(new Item.Properties()));
}
