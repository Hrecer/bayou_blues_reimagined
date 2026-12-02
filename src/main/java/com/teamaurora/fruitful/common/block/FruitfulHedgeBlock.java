package com.teamaurora.fruitful.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.content.building.block.HedgeBlock;
import org.violetmoon.zeta.module.ZetaModule;

public class FruitfulHedgeBlock extends HedgeBlock {
    private final int flammability;
    private final int fireSpreadSpeed;

    public FruitfulHedgeBlock(String regname, @Nullable ZetaModule module, Block fence, Block leaf,
                              int flammability, int fireSpreadSpeed) {
        super(regname, module, fence, leaf);
        this.flammability = flammability;
        this.fireSpreadSpeed = fireSpreadSpeed;
    }

    // Quark's HedgeBlock implements IZetaBlock; the Forge hooks are forwarded to the Zeta
    // variants by IZetaBlockMixin_FAKE, so the values must be declared here, not via Forge.
    @Override
    public int getFlammabilityZeta(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return isWaterlogged(state) ? 0 : this.flammability;
    }

    @Override
    public int getFireSpreadSpeedZeta(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return isWaterlogged(state) ? 0 : this.fireSpreadSpeed;
    }

    private static boolean isWaterlogged(BlockState state) {
        return state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)
                && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }
}
