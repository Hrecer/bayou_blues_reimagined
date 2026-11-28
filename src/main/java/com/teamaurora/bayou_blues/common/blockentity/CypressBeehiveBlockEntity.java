package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.BayouBluesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * cypress_beehive 的方块实体。仅在 Buzzier Bees 存在时随方块一起注册。
 */
public class CypressBeehiveBlockEntity extends FlowerBeehiveBlockEntity {

    public CypressBeehiveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected BlockEntityType<?> beType() {
        return BayouBluesBlockEntities.CYPRESS_BEEHIVE.get();
    }
}
