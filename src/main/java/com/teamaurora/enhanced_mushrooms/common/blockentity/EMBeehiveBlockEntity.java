package com.teamaurora.enhanced_mushrooms.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class EMBeehiveBlockEntity extends BeehiveBlockEntity {
    protected EMBeehiveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    protected abstract BlockEntityType<?> beType();

    @Override
    public BlockEntityType<?> getType() {
        return this.beType();
    }
}
