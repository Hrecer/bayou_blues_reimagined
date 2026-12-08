package com.teamaurora.hanami.common.blockentity;

import com.teamaurora.bayou_blues.common.blockentity.FlowerChestBlockEntity;
import com.teamaurora.hanami.core.registry.HanamiBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 山樱陷阱箱方块实体。与普通箱分开一个 BE 类型，使客户端能给陷阱箱注册带 trapped 贴图的渲染器。
 */
public class YamazakuraTrappedChestBlockEntity extends FlowerChestBlockEntity {

    public YamazakuraTrappedChestBlockEntity(BlockPos pos, BlockState state) {
        super(HanamiBlockEntities.YAMAZAKURA_TRAPPED_CHEST.get(), pos, state);
    }
}
