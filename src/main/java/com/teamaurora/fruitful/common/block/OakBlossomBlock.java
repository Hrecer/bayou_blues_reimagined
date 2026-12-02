package com.teamaurora.fruitful.common.block;

import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.common.ForgeHooks;

public class OakBlossomBlock extends LeavesBlock {
    public static final BooleanProperty POLLINATED = BooleanProperty.create("pollinated");

    public OakBlossomBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(BlockStateProperties.DISTANCE, 7)
                .setValue(BlockStateProperties.PERSISTENT, false)
                .setValue(BlockStateProperties.WATERLOGGED, false)
                .setValue(POLLINATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POLLINATED);
    }

    @Override
    public int getFlammability(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        // Old registerFlammable(30, 60) = encouragement 30 / flammability 60, i.e. vanilla oak leaves.
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 30;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // Match the original: blossoming leaves only moonlight-transform when not persistent.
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

        float moon = level.getMoonBrightness();
        if (!state.getValue(BlockStateProperties.PERSISTENT) && moon <= 0.75F) {
            if (state.getValue(POLLINATED)) {
                level.setBlock(pos, FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, false)
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
                return;
            }
            if (moon <= 0.25F) {
                level.setBlock(pos, FruitfulBlocks.BUDDING_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, false)
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
                return;
            }
            // Unpollinated above quarter moon: keep blossoming, fall through to the light branch.
            // The moon branch must return on transform because its range (<=0.75F) overlaps the
            // light range (>0.25F, <1.0F); without the return a pollinated blossom would be
            // re-transformed in the same tick.
        }

        if (!state.getValue(BlockStateProperties.PERSISTENT)
                && state.getValue(BlockStateProperties.DISTANCE) < 7
                && moon > 0.25F && moon < 1.0F
                && LeafGrowthHelper.canGrow(level, pos)) {
            float f = LeafGrowthHelper.growthSpeed(level, pos);
            if (ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt((int) (25.0F / f) + 1) == 0)) {
                level.setBlock(pos, FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, false)
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
                ForgeHooks.onCropsGrowPost(level, pos, state);
                return;
            }
        }

        super.randomTick(state, level, pos, random);
    }
}
