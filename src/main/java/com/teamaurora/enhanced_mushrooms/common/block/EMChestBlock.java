package com.teamaurora.enhanced_mushrooms.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.violetmoon.quark.content.building.block.VariantChestBlock;
import org.violetmoon.zeta.module.ZetaModule;

import java.util.function.BiFunction;
import java.util.function.Supplier;

public class EMChestBlock extends VariantChestBlock {
    private final BiFunction<BlockPos, BlockState, BlockEntity> beFactory;

    public EMChestBlock(String type, Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                        BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties props) {
        super(type, (ZetaModule) null, beType, props);
        this.beFactory = beFactory;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.beFactory.apply(pos, state);
    }
}
