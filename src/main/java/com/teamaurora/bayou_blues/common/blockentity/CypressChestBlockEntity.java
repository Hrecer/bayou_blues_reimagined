package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.BayouBluesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 丝柏箱子方块实体。普通箱与陷阱箱共用一个 BE 类型（validBlocks 同时登记两者）。
 */
public class CypressChestBlockEntity extends FlowerChestBlockEntity {

    public CypressChestBlockEntity(BlockPos pos, BlockState state) {
        super(BayouBluesBlockEntities.CYPRESS_CHEST.get(), pos, state);
    }
}
