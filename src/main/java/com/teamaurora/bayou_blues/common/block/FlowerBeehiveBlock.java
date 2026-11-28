package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

/**
 * 蜂箱方块：覆写 newBlockEntity 绑定自己的 BE 类型（BE 构造以 {@link BiFunction} 注入）。
 */
public class FlowerBeehiveBlock extends BeehiveBlock {

    private final BiFunction<BlockPos, BlockState, BlockEntity> beFactory;

    public FlowerBeehiveBlock(BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties properties) {
        super(properties);
        this.beFactory = beFactory;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.beFactory.apply(pos, state);
    }
}
