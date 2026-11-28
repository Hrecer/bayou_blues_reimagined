package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.BayouBluesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 丝柏陷阱箱方块实体。与普通箱分开一个 BE 类型，使客户端能按 BE 类型
 * 注册 isTrap=true 的渲染器（陷阱箱有专属锁扣贴图，不能与普通箱共用渲染器）。
 */
public class CypressTrappedChestBlockEntity extends FlowerChestBlockEntity {

    public CypressTrappedChestBlockEntity(BlockPos pos, BlockState state) {
        super(BayouBluesBlockEntities.CYPRESS_TRAPPED_CHEST.get(), pos, state);
    }
}
