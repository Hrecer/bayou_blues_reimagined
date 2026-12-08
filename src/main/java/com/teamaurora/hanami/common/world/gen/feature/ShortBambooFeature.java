package com.teamaurora.hanami.common.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 短竹（照 1.16 {@code ShortBambooFeature}）：高 2~6，最后一节为叶，且<b>无论写入与否都返回 true</b>。
 * 1.16 的 {@code ProbabilityConfig} 参数完全未被读取，故 1.20.1 直接用
 * {@link NoneFeatureConfiguration}（§5.1）。
 */
public class ShortBambooFeature extends Feature<NoneFeatureConfiguration> {

    private static final BlockState BAMBOO_BASE = Blocks.BAMBOO.defaultBlockState()
            .setValue(BambooStalkBlock.AGE, 1)
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)
            .setValue(BambooStalkBlock.STAGE, 0);
    private static final BlockState BAMBOO_LARGE_LEAVES = BAMBOO_BASE
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE)
            .setValue(BambooStalkBlock.STAGE, 1);
    private static final BlockState BAMBOO_SMALL_LEAVES = BAMBOO_BASE
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL)
            .setValue(BambooStalkBlock.STAGE, 1);

    public ShortBambooFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource rand = context.random();

        if (pos.getY() <= 1) {
            return false;
        }
        if (!level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
            return false;
        }

        int height = rand.nextInt(5) + 2;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        boolean flag = true;

        for (int j = 0; j < height && flag; ++j) {
            mutable.setWithOffset(pos, 0, j, 0);
            if (isAir(level, mutable)) {
                if ((height < 4 && j == height - 1) || (height >= 4 && j == height - 2)) {
                    level.setBlock(mutable, BAMBOO_SMALL_LEAVES, 2);
                } else if (height >= 4 && j == height - 1) {
                    level.setBlock(mutable, BAMBOO_LARGE_LEAVES, 2);
                } else {
                    level.setBlock(mutable, BAMBOO_BASE, 2);
                }
            } else {
                flag = false;
            }
        }
        return true;
    }

    private static boolean isAir(WorldGenLevel level, BlockPos pos) {
        // 1.16 走 Forge canBeReplacedByLeaves = 空气 || 树叶（不是 canBeReplaced 的宽口径）
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES));
    }
}
