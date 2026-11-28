package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * 开花紫荆木（六面树皮）：行为同 {@link FloweringLogBlock}。
 */
public class FloweringWoodBlock extends StrippablePillarBlock {
    private final Supplier<? extends Block> snipBlock;

    public FloweringWoodBlock(Supplier<? extends Block> snippedBlock, Supplier<? extends Block> strippedBlock, Properties properties) {
        super(strippedBlock, properties);
        this.snipBlock = snippedBlock;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack item = player.getItemInHand(hand);
        if (item.getItem() instanceof ShearsItem) {
            level.playSound(null, pos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
            level.setBlock(pos, this.snipBlock.get().defaultBlockState().setValue(AXIS, state.getValue(AXIS)), 2);
            if (player instanceof ServerPlayer serverPlayer && !player.getAbilities().instabuild) {
                item.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
