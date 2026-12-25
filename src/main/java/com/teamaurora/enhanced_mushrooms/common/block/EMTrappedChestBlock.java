package com.teamaurora.enhanced_mushrooms.common.block;

import com.teamaurora.bayou_blues.common.block.FlowerTrappedChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/** 蘑菇陷阱箱：与宿主 {@link FlowerTrappedChestBlock} 方法体零差异，仅复用（D13 薄委托，保留类名/包名/构造签名）。 */
public class EMTrappedChestBlock extends FlowerTrappedChestBlock {
    public EMTrappedChestBlock(String type, Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                               BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties props) {
        super(type, beType, beFactory, props);
    }
}
