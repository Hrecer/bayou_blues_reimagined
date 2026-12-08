package com.teamaurora.hanami.common.block;

import com.teamaurora.hanami.core.registry.HanamiParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

/**
 * 樱桃山樱叶：右键摘樱桃并变回普通山樱叶。
 *
 * <p>Shift 右键放行给父类；否则弹出 1 个果实、播放甜浆果丛采摘音，
 * 并把自身换成普通叶（保留 PERSISTENT / DISTANCE / WATERLOGGED 三属性）。
 */
public class CherryYamazakuraLeavesBlock extends LeavesBlock {
    private final Block leavesBlock;
    private final Supplier<Item> fruitItem;

    public CherryYamazakuraLeavesBlock(Properties properties, Block leaves, Supplier<Item> fruit) {
        super(properties);
        this.leavesBlock = leaves;
        this.fruitItem = fruit;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return super.use(state, level, pos, player, hand, hit);
        }

        popResource(level, pos, new ItemStack(fruitItem.get(), 1));
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
                1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        level.setBlock(pos, leavesBlock.defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, state.getValue(LeavesBlock.PERSISTENT))
                .setValue(LeavesBlock.DISTANCE, state.getValue(LeavesBlock.DISTANCE))
                .setValue(LeavesBlock.WATERLOGGED, state.getValue(LeavesBlock.WATERLOGGED)), 2);

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        super.animateTick(state, level, pos, rand);
        int particleChance = 60;

        if (level.isRaining() || level.isThundering()) particleChance -= 15;
        if (level.getMoonBrightness() == 1.0F) particleChance -= 30;

        if (rand.nextInt(particleChance) == 0) {
            BlockPos below = pos.below();
            if (level.isEmptyBlock(below)) {
                double x = (float) pos.getX() + rand.nextFloat();
                double y = (float) pos.getY() - 0.05D;
                double z = (float) pos.getZ() + rand.nextFloat();
                double wind = 0;

                if (level.isRaining() || level.isThundering()) wind += 0.05F;
                if (level.getMoonBrightness() == 1.0F) wind += 0.1F;

                level.addParticle(HanamiParticles.BLOSSOM.get(), x, y, z, wind, 0.0F, 0.0F);
            }
        }
    }
}
