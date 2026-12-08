package com.teamaurora.hanami.common.blockentity;

import com.teamaurora.bayou_blues.common.blockentity.FlowerChestBlockEntity;
import com.teamaurora.hanami.core.registry.HanamiBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 山樱箱子方块实体（普通箱）。基类复用宿主 {@link FlowerChestBlockEntity}（含陷阱箱红石补发）。
 */
public class YamazakuraChestBlockEntity extends FlowerChestBlockEntity {

    public YamazakuraChestBlockEntity(BlockPos pos, BlockState state) {
        super(HanamiBlockEntities.YAMAZAKURA_CHEST.get(), pos, state);
    }
}
