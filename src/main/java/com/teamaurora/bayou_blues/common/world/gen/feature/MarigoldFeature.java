package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 万寿菊丛。逐行翻译自 1.16.5 {@code MarigoldFeature}。
 *
 * <p>7×7×7 立方内随机放置。variant 初始 1/4 随机（0 晴天 / 1 阴天 / 2 高万寿菊 / 3 跳过）；
 * 外围两圈各有一道 1/3 概率强制改为 variant 3（即外围更容易跳过，保证中心更密）。
 */
public class MarigoldFeature extends Feature<NoneFeatureConfiguration> {

    public MarigoldFeature(Codec<NoneFeatureConfiguration> config) {
        super(config);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos pos = ctx.origin();

        int i = 0;
        for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-3, -3, -3), pos.offset(3, 3, 3))) {
            if (!pos.closerThan(pos2, 3.0)) {
                continue;
            }
            if (!FlowerBlocks.get("sunny_marigold").get().defaultBlockState().canSurvive(level, pos2)) {
                continue;
            }
            if (!isAir(level, pos2)) {
                continue;
            }

            int variant = rand.nextInt(4);
            if (!pos.closerThan(pos2, 2.0) && rand.nextInt(3) == 0) {
                variant = 3;
            }
            if (!pos.closerThan(pos2, 1.0) && rand.nextInt(3) == 0) {
                variant = 3;
            }

            if (variant == 0) {
                level.setBlock(pos2, FlowerBlocks.get("sunny_marigold").get().defaultBlockState(), 2);
                i++;
                continue;
            }
            if (variant == 1) {
                level.setBlock(pos2, FlowerBlocks.get("shady_marigold").get().defaultBlockState(), 2);
                i++;
                continue;
            }
            if (variant != 2) {
                continue;
            }
            if (!FlowerBlocks.TALL_MARIGOLD.get().defaultBlockState().canSurvive(level, pos2)
                    || !isAir(level, pos2.above())) {
                continue;
            }
            DoublePlantBlock.placeAt(level, FlowerBlocks.TALL_MARIGOLD.get().defaultBlockState(), pos2, 2);
            i++;
        }
        return i > 0;
    }

    private static boolean isAir(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir());
    }
}
