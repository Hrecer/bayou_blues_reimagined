package com.teamaurora.bayou_blues.common.block.trees;

import com.teamaurora.bayou_blues.core.registry.FlowerFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

/**
 * 蓝叶蓝花楹树苗：50% 普通树型 / 50% 开花树型；有蜂巢条件（hasBeegood）时用带蜂巢的版本。
 *
 * <p>逻辑与 {@link JacarandaTree} 完全同构，只是指向蓝花楹变种的 configured feature。
 * 1.18 对应类 {@code BlueJacarandaTreeGrower}（用 {@code Holder.direct}，
 * 1.20.1 改为数据包驱动的 {@link ResourceKey}）。
 *
 * <p>注意：这里的 50% 是「蓝叶树内部的开花树型占比」，与「蓝叶树在群系中的 15% 稀有度」
 * 是两个独立的数。后者由 {@code trees_jacaranda_mixed} 的 chance 分支控制。
 */
public class BlueJacarandaTree extends AbstractTreeGrower {
    @Nullable
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasBeegood) {
        if (random.nextBoolean()) {
            return hasBeegood ? FlowerFeatures.Configured.BLUE_JACARANDA_BEES_005 : FlowerFeatures.Configured.BLUE_JACARANDA;
        }
        return hasBeegood ? FlowerFeatures.Configured.FLOWERING_BLUE_JACARANDA_BEES_005 : FlowerFeatures.Configured.FLOWERING_BLUE_JACARANDA;
    }
}