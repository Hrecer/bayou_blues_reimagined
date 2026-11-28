package com.teamaurora.bayou_blues.common.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 蜂箱方块实体基类。原版 BeehiveBlockEntity 把类型写死为 BlockEntityType.BEEHIVE
 * （validBlocks 只含原版蜂巢），1.20.1 的 BE 校验会让我们的蜂箱 BE 被判无效。
 * 原版没有 setter 也没有带类型的构造器，只能覆写 getType()。
 */
public abstract class FlowerBeehiveBlockEntity extends BeehiveBlockEntity {

    protected FlowerBeehiveBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    protected abstract BlockEntityType<?> beType();

    @Override
    public BlockEntityType<?> getType() {
        return this.beType();
    }
}
