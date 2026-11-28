package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.violetmoon.quark.content.building.block.VariantChestBlock;
import org.violetmoon.zeta.module.ZetaModule;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * 箱子方块：覆写 newBlockEntity，产生绑定自己 BE 类型的 BE
 * （Quark 父类产生的 BE 类型写死为 Quark 的 chestTEType，有效方块不含我们的箱子，
 * 放置后 BE 被判无效移除）。
 *
 * <p>BE 构造以 {@link BiFunction} 注入，一套方块类可服务多种木材。
 */
public class FlowerChestBlock extends VariantChestBlock {

    private final BiFunction<BlockPos, BlockState, BlockEntity> beFactory;

    public FlowerChestBlock(String type, Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                            BiFunction<BlockPos, BlockState, BlockEntity> beFactory, Properties props) {
        super(type, (ZetaModule) null, beType, props);
        this.beFactory = beFactory;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.beFactory.apply(pos, state);
    }
}
