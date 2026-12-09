package com.teamaurora.fruitful.core.other;

import com.teamaurora.bayou_blues.common.util.ModUtil;
import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import com.teamaurora.fruitful.core.registry.FruitfulItems;

public class FruitfulCompat {

    public static void registerCompostables() {
        ModUtil.registerCompostable(FruitfulBlocks.APPLE_OAK_LEAVES.get(), 0.95F);
        ModUtil.registerCompostable(FruitfulBlocks.FLOWERING_OAK_LEAVES.get(), 0.5F);
        ModUtil.registerCompostable(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), 0.3F);
        ModUtil.registerCompostable(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), 0.5F);

        ModUtil.registerCompostable(FruitfulBlocks.APPLE_OAK_LEAF_CARPET.get(), 0.95F);
        ModUtil.registerCompostable(FruitfulBlocks.FLOWERING_OAK_LEAF_CARPET.get(), 0.5F);
        ModUtil.registerCompostable(FruitfulBlocks.BUDDING_OAK_LEAF_CARPET.get(), 0.3F);
        ModUtil.registerCompostable(FruitfulBlocks.BLOSSOMING_OAK_LEAF_CARPET.get(), 0.5F);

        ModUtil.registerCompostable(FruitfulBlocks.FLOWERING_OAK_SAPLING.get(), 0.5F);

        ModUtil.registerCompostable(FruitfulItems.BAKED_APPLE.get(), 0.85F);
    }
}
