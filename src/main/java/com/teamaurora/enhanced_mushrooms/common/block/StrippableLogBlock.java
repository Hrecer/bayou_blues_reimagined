package com.teamaurora.enhanced_mushrooms.common.block;

import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class StrippableLogBlock extends RotatedPillarBlock {
    private final Supplier<? extends Block> strippedBlock;

    public StrippableLogBlock(Supplier<? extends Block> strippedBlock, Properties properties) {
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
