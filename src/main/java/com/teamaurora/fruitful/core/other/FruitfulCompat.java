package com.teamaurora.fruitful.core.other;

import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import com.teamaurora.fruitful.core.registry.FruitfulItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

public class FruitfulCompat {

    public static void registerCompostables() {
        compost(FruitfulBlocks.APPLE_OAK_LEAVES.get(), 0.95F);
        compost(FruitfulBlocks.FLOWERING_OAK_LEAVES.get(), 0.5F);
        compost(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), 0.3F);
        compost(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), 0.5F);

        compost(FruitfulBlocks.APPLE_OAK_LEAF_CARPET.get(), 0.95F);
        compost(FruitfulBlocks.FLOWERING_OAK_LEAF_CARPET.get(), 0.5F);
        compost(FruitfulBlocks.BUDDING_OAK_LEAF_CARPET.get(), 0.3F);
        compost(FruitfulBlocks.BLOSSOMING_OAK_LEAF_CARPET.get(), 0.5F);

        compost(FruitfulBlocks.FLOWERING_OAK_SAPLING.get(), 0.5F);

        compost(FruitfulItems.BAKED_APPLE.get(), 0.85F);
    }

    private static void compost(ItemLike item, float chance) {
        ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
    }
}
