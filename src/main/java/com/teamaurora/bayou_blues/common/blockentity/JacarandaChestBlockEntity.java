package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.FlowerBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class JacarandaChestBlockEntity extends FlowerChestBlockEntity {
    public JacarandaChestBlockEntity(BlockPos pos, BlockState state) {
        super(FlowerBlockEntities.JACARANDA_CHEST.get(), pos, state);
    }
}
