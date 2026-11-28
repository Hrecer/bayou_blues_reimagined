package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 喜林草（nemophila）成簇生长。
 *
 * <p>1.18 上游是「半径 3 的球体内每格 50%」，单次约 60 朵且边缘是硬球形边界，
 * 实际观感是规整的圆斑、连成整片。这里改成「在 7×7 内随机散布 4~8 朵」，
 * 得到松散的一小撮，边缘自然。
 *
 * <p>每个散布点会在 y±1 内找一个能存活的位置，使花丛贴合起伏地形而不是悬空。
 */
public class NemophilaFeature extends Feature<NoneFeatureConfiguration> {

    /** 单次成簇的最少/最多朵数（含）。 */
    private static final int MIN_PER_PATCH = 4;
    private static final int MAX_PER_PATCH = 8;

    /** 水平散布半径（7×7）。 */
    private static final int XZ_RADIUS = 3;

    public NemophilaFeature(Codec<NoneFeatureConfiguration> config) {
        super(config);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos origin = ctx.origin();
        BlockState state = FlowerBlocks.get("nemophila").get().defaultBlockState();

        int tries = MIN_PER_PATCH + rand.nextInt(MAX_PER_PATCH - MIN_PER_PATCH + 1);
        int placed = 0;
        for (int i = 0; i < tries; i++) {
            BlockPos base = origin.offset(
                    rand.nextInt(XZ_RADIUS * 2 + 1) - XZ_RADIUS,
                    0,
                    rand.nextInt(XZ_RADIUS * 2 + 1) - XZ_RADIUS);
            if (tryPlaceAt(level, base, state)) {
                placed++;
            }
        }
        return placed > 0;
    }

    /** 在 base 的 y±1 内找一个「空气 + 可存活」的位置放下，贴合坡地。 */
    private static boolean tryPlaceAt(WorldGenLevel level, BlockPos base, BlockState state) {
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos pos = base.offset(0, dy, 0);
            if (level.isStateAtPosition(pos, s -> s.isAir()) && state.canSurvive(level, pos)) {
                level.setBlock(pos, state, 2);
                return true;
            }
        }
        return false;
    }
}
