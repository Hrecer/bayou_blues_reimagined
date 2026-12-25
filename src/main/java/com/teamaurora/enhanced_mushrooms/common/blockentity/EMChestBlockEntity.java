package com.teamaurora.enhanced_mushrooms.common.blockentity;

import com.teamaurora.bayou_blues.common.blockentity.FlowerChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 蘑菇箱 BE：与宿主 {@link FlowerChestBlockEntity} 的陷阱箱红石补发逻辑零差异，直接复用（D13）。 */
public class EMChestBlockEntity extends FlowerChestBlockEntity {
    public EMChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
