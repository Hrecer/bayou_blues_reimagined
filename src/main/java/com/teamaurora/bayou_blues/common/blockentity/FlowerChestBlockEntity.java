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
 * <p>子类分两种用法：
 * <ul>
 *   <li><b>花田木材</b>（jacaranda/redbud）：一个 BE 类型同时登记普通箱与陷阱箱（validBlocks 含两者），
 *       客户端只注册 isTrap=false 的渲染器（上游 TMP 既定行为）。</li>
 *   <li><b>丝柏</b>：普通箱与陷阱箱各一个 BE 类型，使客户端能给陷阱箱注册 isTrap=true 的渲染器
 *       （专属锁扣贴图）。</li>
 * </ul>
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
