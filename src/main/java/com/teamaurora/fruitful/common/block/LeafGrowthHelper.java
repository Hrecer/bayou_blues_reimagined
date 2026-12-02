package com.teamaurora.fruitful.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class LeafGrowthHelper {
    private LeafGrowthHelper() {
    }

    // Mirrors ReFruitful's AbstractFruitfulLeavesBlock.getGrowthSpeed: a dense canopy halves the
    // per-tick growth chance. Any block extending LeavesBlock counts, vanilla or modded.
    public static float growthSpeed(ServerLevel level, BlockPos pos) {
        float f = 1.0F;
        BlockPos north = pos.north();
        BlockPos south = pos.south();
        BlockPos west = pos.west();
        BlockPos east = pos.east();
        boolean flag = isLeaf(level, west) || isLeaf(level, east);
        boolean flag1 = isLeaf(level, north) || isLeaf(level, south);
        if (flag && flag1) {
            f /= 2.0F;
        } else {
            boolean flag2 = isLeaf(level, pos.above()) || isLeaf(level, pos.below());
            boolean flag3 = isLeaf(level, west.north())
                    || isLeaf(level, east.north())
                    || isLeaf(level, east.south())
                    || isLeaf(level, west.south());
            if (flag3 || flag2) {
                f /= 2.0F;
            }
        }
        return f;
    }

    public static boolean canGrow(ServerLevel level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 7;
    }

    private static boolean isLeaf(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof LeavesBlock;
    }
}
