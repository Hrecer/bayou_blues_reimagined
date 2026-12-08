package com.teamaurora.hanami.common.blockentity;

import com.teamaurora.bayou_blues.common.blockentity.FlowerBeehiveBlockEntity;
import com.teamaurora.hanami.core.registry.HanamiBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 山樱蜂巢方块实体。基类复用宿主 {@link FlowerBeehiveBlockEntity}（覆写 getType 绑定自身类型）。
 */
public class YamazakuraBeehiveBlockEntity extends FlowerBeehiveBlockEntity {

    public YamazakuraBeehiveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected BlockEntityType<?> beType() {
        return HanamiBlockEntities.YAMAZAKURA_BEEHIVE.get();
    }
}
