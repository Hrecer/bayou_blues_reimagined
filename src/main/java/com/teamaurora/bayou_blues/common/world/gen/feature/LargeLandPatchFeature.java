package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

/**
 * Same cube falloff as LargePatchFeature, but only places on air positions
 * that can survive and sit on top of dirt.
 */
public class LargeLandPatchFeature extends LargePatchFeature {
    public LargeLandPatchFeature(Codec<BlockStateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BlockStateConfiguration> context) {
        WorldGenLevel world = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockState state = context.config().state;

        int i = 0;
        for (BlockPos newPos : BlockPos.betweenClosed(origin.offset(-6, -6, -6), origin.offset(6, 6, 6))) {
            if (state.canSurvive(world, newPos) && world.getBlockState(newPos).isAir()
                && world.getBlockState(newPos.below()).is(Blocks.DIRT)
                && !nearWater(world, newPos)
                && random.nextFloat() <= 1.0F - (float) newPos.distSqr(origin) / 72.0F) {
                world.setBlock(newPos, state, 3);
                i++;
            }
        }

        return i > 0;
    }

    private static boolean nearWater(WorldGenLevel world, BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (world.getFluidState(pos.offset(dx, dy, dz)).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
