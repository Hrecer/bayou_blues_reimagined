package com.teamaurora.bayou_blues.common.blockentity;

import com.teamaurora.bayou_blues.core.registry.FlowerBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.violetmoon.quark.content.building.block.VariantTrappedChestBlock;
import org.violetmoon.quark.content.building.block.be.VariantChestBlockEntity;

/**
 * 箱子方块实体基类。
 *
 * <p>Quark 的 VariantChestBlockEntity 无参构造把类型写死为 Quark 自己的 chestTEType，
 * 而 1.20.1 会在 BE 入区时校验 {@code getType().isValid(state)}；Quark 类型的 validBlocks
 * 不含我们的箱子，校验失败后 BE 被丢弃，箱子既不能交互也不渲染。这里通过受保护的类型
 * 构造器绑定自己的 BE 类型。
 *
 * <p>陷阱箱的红石信号：Quark 的 VariantTrappedChestBlock 自身不发信号，按方块类型补上。
 *
 * <p>全模组四套木材统一为普通箱/陷阱箱各一个 BE 类型（精确 validBlocks 校验）；
 * 客户端贴图由 {@link com.teamaurora.bayou_blues.client.ChestSkinRenderer} 按方块判定，
 * 不依赖 BE 类型拆分。
 */
public abstract class FlowerChestBlockEntity extends VariantChestBlockEntity {

    protected FlowerChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void signalOpenCount(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, int prevOpenCount, int openCount) {
        super.signalOpenCount(level, pos, state, prevOpenCount, openCount);
        if (state.getBlock() instanceof VariantTrappedChestBlock && prevOpenCount != openCount) {
            Block block = state.getBlock();
            level.updateNeighborsAt(pos, block);
            level.updateNeighborsAt(pos.below(), block);
        }
    }
}
