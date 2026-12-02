package com.teamaurora.fruitful.common.block;

import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.ForgeHooks;

public class OakFlowerLeavesBlock extends LeavesBlock {
    public OakFlowerLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int getFlammability(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, Direction direction) {
        // Old registerFlammable(30, 60) = encouragement 30 / flammability 60, i.e. vanilla oak leaves.
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 30;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // Non-persistent leaves must always tick so the moon-phase swap can run on attached
        // leaves, and detached ones still decay through the vanilla random tick below.
        // Persistent (sheared/placed) leaves are decorative and never change.
        return !state.getValue(BlockStateProperties.PERSISTENT);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Detached leaf: hand off to vanilla decay and skip the moon-phase swap entirely,
        // otherwise the leaf would transform *and* be removed in the same tick.
        if (!state.getValue(BlockStateProperties.PERSISTENT) && state.getValue(BlockStateProperties.DISTANCE) == 7) {
            super.randomTick(state, level, pos, random);
            return;
        }

        if (level.getMoonBrightness() == 1.0F && !state.getValue(BlockStateProperties.PERSISTENT)) {
            boolean canBlossom = true;
            for (Direction dir : Direction.values()) {
                if (level.getBlockState(pos.relative(dir)).getBlock() instanceof OakBlossomBlock) {
                    canBlossom = false;
                }
            }

            if (canBlossom) {
                level.setBlock(pos, FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, false)
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED))
                        .setValue(OakBlossomBlock.POLLINATED, level.random.nextInt(250) == 0), 3);
            } else if (state.getBlock() != FruitfulBlocks.FLOWERING_OAK_LEAVES.get()) {
                level.setBlock(pos, FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, false)
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
            }
        }

        // Light-driven fallback, low priority: the moon branch above owns full moon (==1.0F) and
        // the light branch requires moon < 1.0F, so the two ranges are disjoint and no return is
        // needed after a full-moon transform (matches F's existing shape; super.randomTick only
        // decays detached leaves, which returned above). OakBlossomBlock differs: its moon range
        // (<=0.75F) overlaps its light range, so there the moon branch must return.
        if (!state.getValue(BlockStateProperties.PERSISTENT)
                && state.getValue(BlockStateProperties.DISTANCE) < 7
                && LeafGrowthHelper.canGrow(level, pos)) {
            float moon = level.getMoonBrightness();
            boolean budding = state.getBlock() == FruitfulBlocks.BUDDING_OAK_LEAVES.get();
            if (moon < 1.0F) {
                boolean noBlossomNearby = true;
                for (Direction dir : Direction.values()) {
                    if (level.getBlockState(pos.relative(dir)).getBlock() instanceof OakBlossomBlock) {
                        noBlossomNearby = false;
                        break;
                    }
                }
                if (budding || (moon > 0.25F && noBlossomNearby)) {
                    float f = LeafGrowthHelper.growthSpeed(level, pos);
                    if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt((int) (25.0F / f) + 1) == 0)) {
                        BlockState grown = budding
                                ? FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState()
                                : FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState()
                                        .setValue(OakBlossomBlock.POLLINATED, false);
                        level.setBlock(pos, grown
                                .setValue(BlockStateProperties.PERSISTENT, false)
                                .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                                .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
                        ForgeHooks.onCropsGrowPost(level, pos, state);
                        return;
                    }
                }
            }
        }

        super.randomTick(state, level, pos, random);
    }
}
