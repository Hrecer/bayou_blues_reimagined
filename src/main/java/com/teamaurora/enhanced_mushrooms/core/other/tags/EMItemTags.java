package com.teamaurora.enhanced_mushrooms.core.other.tags;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class EMItemTags {
    private static TagKey<Item> itemTag(String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, name));
    }

    public static final TagKey<Item> MUSHROOM_STEMS = itemTag("mushroom_stems");
    public static final TagKey<Item> BROWN_MUSHROOM_STEMS = itemTag("brown_mushroom_stems");
    public static final TagKey<Item> GLOWSHROOM_STEMS = itemTag("glow_shroom_stems");
}
