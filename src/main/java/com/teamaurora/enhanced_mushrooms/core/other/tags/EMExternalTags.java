package com.teamaurora.enhanced_mushrooms.core.other.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class EMExternalTags {
    private static TagKey<Block> blockTag(String ns, String path) {
        return TagKey.create(Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ns, path));
    }

    private static TagKey<Item> itemTag(String ns, String path) {
        return TagKey.create(Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ns, path));
    }

    public static final TagKey<Block> WOODEN_BOARDS = blockTag("woodworks", "wooden_boards");
    public static final TagKey<Block> WOODEN_CHESTS = blockTag("blueprint", "wooden_chests");
    public static final TagKey<Block> WOODEN_TRAPPED_CHESTS = blockTag("blueprint", "wooden_trapped_chests");
    public static final TagKey<Block> WOODEN_LADDERS = blockTag("blueprint", "wooden_ladders");
    public static final TagKey<Block> WOODEN_BEEHIVES = blockTag("blueprint", "wooden_beehives");
    public static final TagKey<Block> WOODEN_BOOKSHELVES = blockTag("blueprint", "wooden_bookshelves");
    public static final TagKey<Block> WOODEN_CHISELED_BOOKSHELVES = blockTag("blueprint", "wooden_chiseled_bookshelves");

    public static final TagKey<Item> ITEM_WOODEN_BOARDS = itemTag("woodworks", "wooden_boards");
    public static final TagKey<Item> ITEM_WOODEN_CHESTS = itemTag("blueprint", "wooden_chests");
    public static final TagKey<Item> ITEM_WOODEN_TRAPPED_CHESTS = itemTag("blueprint", "wooden_trapped_chests");
    public static final TagKey<Item> ITEM_WOODEN_LADDERS = itemTag("blueprint", "wooden_ladders");
    public static final TagKey<Item> ITEM_WOODEN_BEEHIVES = itemTag("blueprint", "wooden_beehives");
    public static final TagKey<Item> ITEM_WOODEN_BOOKSHELVES = itemTag("blueprint", "wooden_bookshelves");
    public static final TagKey<Item> ITEM_WOODEN_CHISELED_BOOKSHELVES = itemTag("blueprint", "wooden_chiseled_bookshelves");
    public static final TagKey<Item> FURNACE_BOATS = itemTag("boatload", "furnace_boats");
    public static final TagKey<Item> LARGE_BOATS = itemTag("boatload", "large_boats");

    private EMExternalTags() {}
}
