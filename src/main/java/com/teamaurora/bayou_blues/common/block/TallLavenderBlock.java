package com.teamaurora.bayou_blues.common.block;

import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 高薰衣草：双层花（继承 TallFlowerBlock）。
 *
 * <p>与上游 1.16.5 的差异：上游 {@code tall_lavender} 没有物品，若沿用
 * {@link TallFlowerBlock} 的骨粉逻辑（掉落自身物品）会掉出空气。这里覆写骨粉，
 * 改为给 2 个薰衣草物品，与右键收获行为保持一致。
 */
public class TallLavenderBlock extends TallFlowerBlock {
    public TallLavenderBlock(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(FlowerItems.LAVENDER.get());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        popResource(level, pos, new ItemStack(FlowerItems.LAVENDER.get(), 2));
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        int down = state.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1;
        BlockPos lowerPos = pos.below(down);
        level.setBlock(lowerPos, FlowerBlocks.LAVENDER.get().defaultBlockState().setValue(LavenderBlock.AGE, 0), 2);
        level.setBlock(lowerPos.above(), Blocks.AIR.defaultBlockState(), 2);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 覆写骨粉：不给自身（无物品），改给 2 个薰衣草。 */
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        popResource(level, pos, new ItemStack(FlowerItems.LAVENDER.get(), 2));
    }
}
