package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.common.block.LavenderBlock;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 薰衣草丛。逐行翻译自 1.16.5 {@code LavenderFeature}。
 *
 * <p>13×13×13 立方内随机放置，两种分支：
 * <ul>
 *   <li>距中心 ≤3 格：1/2 跳过；未跳过时 1/2 放高薰衣草（下方换粗泥）、1/2 放 AGE1–2 矮薰衣草。</li>
 *   <li>距中心 &gt;3 格：1/3 概率，1/2 放 AGE2、1/2 放 AGE0–1。</li>
 * </ul>
 * 1.18 版丢失了矮薰衣草分支（只放高薰衣草），本实现以 1.16.5 为准。
 */
public class LavenderFeature extends Feature<NoneFeatureConfiguration> {

    public LavenderFeature(Codec<NoneFeatureConfiguration> config) {
        super(config);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos pos = ctx.origin();

        int i = 0;
        for (BlockPos pos2 : BlockPos.betweenClosed(pos.offset(-6, -6, -6), pos.offset(6, 6, 6))) {
            if (!pos.closerThan(pos2, 6.0)) {
                continue;
            }
            if (!FlowerBlocks.LAVENDER.get().defaultBlockState().canSurvive(level, pos2)) {
                continue;
            }
            if (!isAir(level, pos2)) {
                continue;
            }

            if (pos.closerThan(pos2, 3.0)) {
                if (!rand.nextBoolean()) {
                    continue;
                }
                if (rand.nextBoolean()) {
                    if (!FlowerBlocks.TALL_LAVENDER.get().defaultBlockState().canSurvive(level, pos2)
                            || !isAir(level, pos2.above())) {
                        continue;
                    }
                    DoublePlantBlock.placeAt(level, FlowerBlocks.TALL_LAVENDER.get().defaultBlockState(), pos2, 2);
                    level.setBlock(pos2.below(), Blocks.COARSE_DIRT.defaultBlockState(), 2);
                    i++;
                    continue;
                }
                level.setBlock(pos2, FlowerBlocks.LAVENDER.get().defaultBlockState()
                        .setValue(LavenderBlock.AGE, rand.nextInt(2) + 1), 2);
                i++;
                continue;
            }

            if (rand.nextInt(3) != 0) {
                continue;
            }
            if (rand.nextBoolean()) {
                level.setBlock(pos2, FlowerBlocks.LAVENDER.get().defaultBlockState()
                        .setValue(LavenderBlock.AGE, 2), 2);
            } else {
                level.setBlock(pos2, FlowerBlocks.LAVENDER.get().defaultBlockState()
                        .setValue(LavenderBlock.AGE, rand.nextInt(2)), 2);
            }
            i++;
        }
        return i > 0;
    }

    private static boolean isAir(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir());
    }
}
