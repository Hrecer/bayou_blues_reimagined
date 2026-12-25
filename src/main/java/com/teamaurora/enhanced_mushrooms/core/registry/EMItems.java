package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.mojang.datafixers.util.Pair;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.common.util.EMRegistry;
import com.teamaurora.enhanced_mushrooms.integration.boatload.EMBoatTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EMItems {
    public static final EMRegistry HELPER = EnhancedMushrooms.REGISTRY_HELPER;
    public static final EMRegistry VANILLA_HELPER = EnhancedMushrooms.VANILLA_HELPER;

    public static final RegistryObject<Item> MUSHROOM_STEM = VANILLA_HELPER.createItem("mushroom_stem", () -> new BlockItem(EMBlocks.MUSHROOM_STEM.get(), new Item.Properties()));
    public static final RegistryObject<Item> BROWN_MUSHROOM_STEM = HELPER.createItem("brown_mushroom_stem", () -> new BlockItem(EMBlocks.BROWN_MUSHROOM_STEM.get(), new Item.Properties()));

    public static final Pair<RegistryObject<Item>, RegistryObject<Item>> MUSHROOM_BOAT = HELPER.createBoatAndChestBoatItem("mushroom");
    public static final RegistryObject<Item> MUSHROOM_FURNACE_BOAT = HELPER.createItem("mushroom_furnace_boat", ModList.get().isLoaded(CompatMods.BOATLOAD) ? EMBoatTypes.MUSHROOM_FURNACE_BOAT : () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LARGE_MUSHROOM_BOAT = HELPER.createItem("large_mushroom_boat", ModList.get().isLoaded(CompatMods.BOATLOAD) ? EMBoatTypes.LARGE_MUSHROOM_BOAT : () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> BROWN_MUSHROOM_BOAT = HELPER.createBoatItem("brown_mushroom_boat",
            () -> EMEntities.BROWN_MUSHROOM_BOAT.get(), () -> boatItem("brown_mushroom_boat"), () -> EMBlocks.BROWN_MUSHROOM_PLANKS.get().asItem());
    public static final RegistryObject<Item> GLOWSHROOM_BOAT = HELPER.createBoatItem("glow_shroom_boat",
            () -> EMEntities.GLOWSHROOM_BOAT.get(), () -> boatItem("glow_shroom_boat"), () -> EMBlocks.GLOWSHROOM_PLANKS.get().asItem());

    private static Item boatItem(String path) {
        return ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, path));
    }

    public static final RegistryObject<Item> ROASTED_MUSHROOMS = HELPER.createItem("roasted_mushrooms", () -> new Item(new Item.Properties().food(EMFoods.ROASTED_MUSHROOMS)));
    public static final RegistryObject<Item> BEEF_STEW = HELPER.createItem("beef_stew", () -> new BowlFoodItem(new Item.Properties().stacksTo(1).food(EMFoods.BEEF_STEW)));

    public static void init() {}
}
