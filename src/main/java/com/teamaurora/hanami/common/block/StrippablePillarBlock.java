package com.teamaurora.hanami.common.block;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 可被斧去皮的纵向方块（原木 / 木）。保留 AXIS。
 *
 * <p>等价 1.16 Blueprint {@code AbnormalsLogBlock/WoodBlock} 的 {@code getToolModifiedState}：
 * 1.16 用 {@code transferAllBlockStates}，但原木/木只有 AXIS 一个属性，直接迁移即等价。
 */
public class StrippablePillarBlock extends RotatedPillarBlock {
    private final Supplier<? extends Block> strippedBlock;

    public StrippablePillarBlock(Supplier<? extends Block> strippedBlock, Properties properties) {
        super(properties);
        this.strippedBlock = strippedBlock;
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action, boolean simulate) {
        if (action == ToolActions.AXE_STRIP) {
            BlockState stripped = this.strippedBlock.get().defaultBlockState();
            if (state.hasProperty(BlockStateProperties.AXIS) && stripped.hasProperty(BlockStateProperties.AXIS)) {
                return stripped.setValue(BlockStateProperties.AXIS, state.getValue(BlockStateProperties.AXIS));
            }
            return stripped;
        }
        return super.getToolModifiedState(state, context, action, simulate);
    }
}
