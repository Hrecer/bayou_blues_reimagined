package com.teamaurora.enhanced_mushrooms.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class EMBeehiveBlock extends BeehiveBlock {
    private final BiFunction<BlockPos, BlockState, BlockEntity> beFactory;
    private final Supplier<BlockEntityType<?>> beType;

    public EMBeehiveBlock(BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Supplier<BlockEntityType<?>> beType, Properties properties) {
        super(properties);
        this.beFactory = beFactory;
        this.beType = beType;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.beFactory.apply(pos, state);
    }

    // 原版 getTicker 只认 BlockEntityType.BEEHIVE，自有类型不匹配会让蜂箱完全不 tick。
    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != this.beType.get()) {
            return null;
        }
        BlockEntityTicker<BeehiveBlockEntity> tick = BeehiveBlockEntity::serverTick;
        return (BlockEntityTicker<T>) (BlockEntityTicker<?>) tick;
    }
}
