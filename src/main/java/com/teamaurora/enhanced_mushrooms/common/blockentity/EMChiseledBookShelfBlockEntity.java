package com.teamaurora.enhanced_mushrooms.common.blockentity;

import com.teamaurora.enhanced_mushrooms.core.registry.EMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EMChiseledBookShelfBlockEntity extends ChiseledBookShelfBlockEntity {
    public EMChiseledBookShelfBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return EMBlockEntities.CHISELED_BOOKSHELF.get();
    }
}
