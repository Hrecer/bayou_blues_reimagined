package com.teamaurora.bayou_blues.common.block.trees;

import com.teamaurora.bayou_blues.core.registry.FlowerFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

/**
 * 蓝花楹树苗：20% 普通 / 80% 开花（用户 2026-11-26 定：普通:开花 = 10:40）；
 * 附近有花（hasBeegood）时改用带蜂巢的版本。
 */
public class JacarandaTree extends AbstractTreeGrower {
    @Nullable
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasBeegood) {
        if (random.nextInt(5) == 0) {
            return hasBeegood ? FlowerFeatures.Configured.JACARANDA_BEES_005 : FlowerFeatures.Configured.JACARANDA;
        }
        return hasBeegood ? FlowerFeatures.Configured.FLOWERING_JACARANDA_BEES_005 : FlowerFeatures.Configured.FLOWERING_JACARANDA;
    }
}