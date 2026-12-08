package com.teamaurora.hanami.common.block;

import com.teamaurora.hanami.common.entity.BlombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 花瓣炸弹方块：红石/打火石/火焰弹/着火箭矢均可引爆；被爆炸波及会变成短引信实体。
 *
 * <p>1.20.1 API 迁移：{@code onBlockExploded}→{@code wasExploded}、
 * {@code catchFire}→{@code onCaughtFire}；创造页排序（原 {@code fillItemCategory} 插在 TNT 后）
 * 在 1.16 私有栏里恒退化为追加（方案 §2.1），1.20.1 统一按注册顺序入栏，故删除。
 */
public class BlombBlock extends Block {

    public BlombBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter) {
        explode(level, pos);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!oldState.is(state.getBlock())) {
            if (level.hasNeighborSignal(pos)) {
                onCaughtFire(state, level, pos, null, null);
                level.removeBlock(pos, false);
            }
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.hasNeighborSignal(pos)) {
            onCaughtFire(state, level, pos, null, null);
            level.removeBlock(pos, false);
        }
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        if (!level.isClientSide) {
            BlombEntity blomb = new BlombEntity(level, (double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D);
            blomb.setFuse(level.random.nextInt(blomb.getFuse() / 4) + blomb.getFuse() / 8);
            level.addFreshEntity(blomb);
        }
    }

    private static void explode(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            BlombEntity blomb = new BlombEntity(level, (double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D);
            level.addFreshEntity(blomb);
            level.playSound(null, blomb.getX(), blomb.getY(), blomb.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        Item item = stack.getItem();

        if (item != Items.FLINT_AND_STEEL && item != Items.FIRE_CHARGE) {
            return super.use(state, level, pos, player, hand, hit);
        }

        onCaughtFire(state, level, pos, hit.getDirection(), player);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        if (!player.isCreative()) {
            if (item == Items.FLINT_AND_STEEL) {
                stack.hurtAndBreak(1, player, p -> p.swing(hand, true));
            } else {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide) {
            Entity owner = projectile.getOwner();
            if (projectile.isOnFire()) {
                BlockPos pos = hit.getBlockPos();
                onCaughtFire(state, level, pos, null, owner instanceof LivingEntity living ? living : null);
                level.removeBlock(pos, false);
            }
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }
}
