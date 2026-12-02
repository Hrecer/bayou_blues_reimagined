package com.teamaurora.fruitful.common.block;

import com.teamaurora.fruitful.common.entity.FallingAppleEntity;
import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

public class FruitLeavesBlock extends LeavesBlock {
    private final Supplier<? extends Block> buddingLeaves;
    private final Supplier<? extends Item> fruitItem;

    public FruitLeavesBlock(Properties properties, Supplier<? extends Block> buddingLeaves, Supplier<? extends Item> fruit) {
        super(properties);
        this.buddingLeaves = buddingLeaves;
        this.fruitItem = fruit;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);
        boolean shears = heldItem.is(Items.SHEARS);
        if (!shears && !heldItem.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Block.popResource(level, pos, new ItemStack(fruitItem.get()));
            if (shears) {
                heldItem.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(hand));
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS,
                        1.0F, 0.8F + level.random.nextFloat() * 0.4F);
                level.setBlock(pos, FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, state.getValue(BlockStateProperties.PERSISTENT))
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 2);
            } else {
                level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
                        1.0F, 0.8F + level.random.nextFloat() * 0.4F);
                level.setBlock(pos, buddingLeaves.get().defaultBlockState()
                        .setValue(BlockStateProperties.PERSISTENT, state.getValue(BlockStateProperties.PERSISTENT))
                        .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                        .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 2);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public int getFlammability(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        // Old registerFlammable(30, 60) = encouragement 30 / flammability 60, i.e. vanilla oak leaves.
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 60;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? 0 : 30;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // Non-persistent leaves must always tick so the moon-phase swap can run on attached
        // leaves, and detached ones still decay through the vanilla random tick below.
        // Persistent (sheared/placed) leaves are decorative and never change.
        return !state.getValue(BlockStateProperties.PERSISTENT);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Detached leaf: hand off to vanilla decay and skip the moon-phase swap entirely,
        // otherwise the leaf would drop a fruit *and* be removed in the same tick.
        if (!state.getValue(BlockStateProperties.PERSISTENT) && state.getValue(BlockStateProperties.DISTANCE) == 7) {
            super.randomTick(state, level, pos, random);
            return;
        }

        if (level.getMoonBrightness() <= 0.25F && !state.getValue(BlockStateProperties.PERSISTENT)) {
            Block.popResource(level, pos, new ItemStack(fruitItem.get()));
            if (level.getBlockState(pos.below()).isAir() && random.nextBoolean()) {
                FallingAppleEntity apple = new FallingAppleEntity(level,
                        pos.getX() + random.nextFloat(), pos.getY(), pos.getZ() + random.nextFloat());
                apple.setDeltaMovement(0, -0.05 * random.nextFloat() - 0.05, 0);
                level.addFreshEntity(apple);
            }
            level.setBlock(pos, buddingLeaves.get().defaultBlockState()
                    .setValue(BlockStateProperties.PERSISTENT, false)
                    .setValue(BlockStateProperties.DISTANCE, state.getValue(BlockStateProperties.DISTANCE))
                    .setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED)), 3);
            return;
        }

        // Full moon infection: 1/9 to attempt, then 1/9 per direction, so each neighbour has a
        // 1/81 chance per random tick. Only natural (non-persistent) vanilla oak leaves are
        // converted; the new budding leaf copies the *target's* own distance/waterlogged,
        // unlike R's transformTo which copies the source leaf's PERSISTENT flag.
        if (!state.getValue(BlockStateProperties.PERSISTENT) && level.getMoonBrightness() == 1.0F && random.nextInt(9) == 0) {
            for (Direction dir : Direction.values()) {
                BlockPos relative = pos.relative(dir);
                BlockState target = level.getBlockState(relative);
                if (target.is(Blocks.OAK_LEAVES)
                        && !target.getValue(BlockStateProperties.PERSISTENT)
                        && random.nextInt(9) == 0) {
                    level.setBlock(relative, buddingLeaves.get().defaultBlockState()
                            .setValue(BlockStateProperties.PERSISTENT, false)
                            .setValue(BlockStateProperties.DISTANCE, target.getValue(BlockStateProperties.DISTANCE))
                            .setValue(BlockStateProperties.WATERLOGGED, target.getValue(BlockStateProperties.WATERLOGGED)), 3);
                }
            }
        }

        super.randomTick(state, level, pos, random);
    }
}
