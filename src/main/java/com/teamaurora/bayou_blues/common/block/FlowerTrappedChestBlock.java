package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.violetmoon.quark.content.building.block.VariantTrappedChestBlock;
import org.violetmoon.zeta.module.ZetaModule;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * 陷阱箱方块：同 {@link FlowerChestBlock}，BE 用陷阱箱变体。
 */
public class FlowerTrappedChestBlock extends VariantTrappedChestBlock {

    private final BiFunction<BlockPos, BlockState, BlockEntity> beFactory;

    public FlowerTrappedChestBlock(String type, Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                                      BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties props) {
        super(type, (ZetaModule) null, beType, props);
        this.beFactory = beFactory;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.beFactory.apply(pos, state);
    }
}
