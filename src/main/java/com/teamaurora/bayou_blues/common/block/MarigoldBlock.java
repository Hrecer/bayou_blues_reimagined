package com.teamaurora.bayou_blues.common.block;

import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.effect.MobEffect;

import java.util.function.Supplier;

/**
 * 万寿菊：骨粉后长成高万寿菊（需上方为空且地面合适）。
 */
public class MarigoldBlock extends ThiccFlowerBlock implements BonemealableBlock {
    public MarigoldBlock(Supplier<MobEffect> stewEffect, int stewEffectDuration, Properties properties) {
        super(stewEffect, stewEffectDuration, properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (FlowerBlocks.TALL_MARIGOLD == null) {
            return;
        }
        net.minecraft.world.level.block.TallFlowerBlock tall = (net.minecraft.world.level.block.TallFlowerBlock) FlowerBlocks.TALL_MARIGOLD.get();
        BlockState tallState = tall.defaultBlockState();
        if (tallState.canSurvive(level, pos) && level.isEmptyBlock(pos.above())) {
            DoublePlantBlock.placeAt(level, tallState, pos, 2);
        }
    }
}
