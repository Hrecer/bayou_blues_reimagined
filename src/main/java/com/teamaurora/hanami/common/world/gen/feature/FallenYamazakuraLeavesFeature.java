package com.teamaurora.hanami.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 落叶层（照 1.16 {@code FallenYamazakuraLeavesFeature}）：±3 范围，内圈/十字 95%、外圈 35%，
 * 仅空位且下方草方块。与原版一致返回"是否至少放了一块"。
 */
public class FallenYamazakuraLeavesFeature extends Feature<NoneFeatureConfiguration> {

    public FallenYamazakuraLeavesFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource rand = context.random();
        BlockState state = HanamiBlocks.YAMAZAKURA_LEAF_CARPET.get().defaultBlockState();
        boolean flag = false;

        for (int x = -3; x <= 3; ++x) {
            for (int z = -3; z <= 3; ++z) {
                if ((((Math.abs(x) <= 1 && Math.abs(z) <= 1) || x == 0 || z == 0) && rand.nextInt(20) < 19)
                        || ((Math.abs(x) <= 2 || Math.abs(z) <= 2) && rand.nextInt(20) < 7)) {
                    for (int y = -3; y <= 3; ++y) {
                        BlockPos placePos = pos.offset(x, y, z);
                        if (level.isEmptyBlock(placePos)
                                && placePos.getY() < level.getMaxBuildHeight()
                                && level.getBlockState(placePos.below()).is(Blocks.GRASS_BLOCK)) {
                            level.setBlock(placePos, state, 2);
                            flag = true;
                        }
                    }
                }
            }
        }
        return flag;
    }
}
