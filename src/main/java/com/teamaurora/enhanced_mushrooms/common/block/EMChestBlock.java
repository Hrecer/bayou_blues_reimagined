package com.teamaurora.enhanced_mushrooms.common.block;

import com.teamaurora.bayou_blues.common.block.FlowerChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/** 蘑菇箱：与宿主 {@link FlowerChestBlock} 方法体零差异，仅复用（D13 薄委托，保留类名/包名/构造签名）。 */
public class EMChestBlock extends FlowerChestBlock {
    public EMChestBlock(String type, Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                        BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties props) {
        super(type, beType, beFactory, props);
    }
}
