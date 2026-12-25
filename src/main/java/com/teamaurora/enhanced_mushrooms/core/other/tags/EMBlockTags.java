package com.teamaurora.enhanced_mushrooms.core.other.tags;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class EMBlockTags {
    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, name));
    }

    public static final TagKey<Block> MUSHROOM_STEMS = blockTag("mushroom_stems");
    public static final TagKey<Block> BROWN_MUSHROOM_STEMS = blockTag("brown_mushroom_stems");
    public static final TagKey<Block> GLOWSHROOM_STEMS = blockTag("glow_shroom_stems");
}
