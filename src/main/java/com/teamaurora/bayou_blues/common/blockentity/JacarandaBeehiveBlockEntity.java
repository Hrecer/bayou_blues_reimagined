package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.FlowerBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class JacarandaBeehiveBlockEntity extends FlowerBeehiveBlockEntity {
    public JacarandaBeehiveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected BlockEntityType<?> beType() {
        return FlowerBlockEntities.JACARANDA_BEEHIVE.get();
    }
}
