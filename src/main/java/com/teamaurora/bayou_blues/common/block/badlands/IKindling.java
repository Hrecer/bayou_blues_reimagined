package com.teamaurora.bayou_blues.common.block.badlands;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 引火物接口。原按 Better Badlands 1.16.5 移植，燃烧链在 D18 改为<b>世界级集中调度</b>
 * （{@link KindlingBurnData}），以支持<b>无限接力</b>并规避原版 {@code scheduleTick} 的
 * 21 格上限与 (pos,block) 去重吞 tick 两大硬伤。详见 {@link KindlingBurnData} 类注释。
 *
 * <p>本接口只保留：状态属性、点燃统一入口、交互/邻居/放置/投射物/动画等<b>触发</b>逻辑；
 * 真正的"何时烧毁、向哪传播、如何烧毁"全部下沉到 {@link KindlingBurnData#tick(ServerLevel)}。
 *
 * <p>{@code BURN_DISTANCE} 现仅作"是否燃烧中(>0)"的视觉标记（驱动冒火动画），<b>不再有 21 上限含义</b>；
 * 点燃时统一置 1，烧毁时整块变空气。{@code IS_BURNED} 保留以兼容旧存档状态与 blockstate 定义。
 */
public interface IKindling {
    IntegerProperty BURN_DISTANCE = IntegerProperty.create("burn_distance", 0, 21);
    BooleanProperty IS_BURNED = BooleanProperty.create("is_burned");

    /**
     * 统一点燃入口：设 {@code BURN_DISTANCE=1} 并加入 {@link KindlingBurnData} 燃烧队列。
     * 幂等——已在队列则无操作（防重入/防环）。仅服务端执行。
     */
    static void ignite(Level level, BlockPos pos) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof IKindling)) {
            return;
        }
        if (KindlingBurnData.get(serverLevel).ignite(serverLevel, pos)) {
            level.setBlock(pos, state.setValue(BURN_DISTANCE, 1), 3);
        }
    }

    default void onProjectileHitKindling(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!level.isClientSide && projectile.isOnFire()) {
            ignite(level, hit.getBlockPos());
        }
    }

    default InteractionResult useKindling(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
            level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            if (!level.isClientSide) {
                ignite(level, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    default void neighborChangedKindling(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (level.isClientSide) {
            return;
        }
        boolean lava = false;
        boolean fire = false;
        for (Direction dir : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(dir));
            if (neighbor.is(Blocks.LAVA)) {
                lava = true;
            } else if (neighbor.is(Blocks.FIRE)) {
                fire = true;
            }
        }
        if (lava) {
            level.destroyBlock(pos, false);
        } else if (fire) {
            ignite(level, pos);
        }
    }

    default void onPlaceKindling(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (level.isClientSide) {
            return;
        }
        boolean lava = false;
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).is(Blocks.LAVA)) {
                lava = true;
                break;
            }
        }
        if (lava) {
            level.destroyBlock(pos, false);
        } else {
            // 邻接火则自动点燃（原版"放置时安排一次 tick 检查邻火"的等价语义）。
            for (Direction dir : Direction.values()) {
                if (level.getBlockState(pos.relative(dir)).is(Blocks.FIRE)) {
                    ignite(level, pos);
                    break;
                }
            }
        }
    }

    /** 客户端每帧：阴燃时冒出火焰与烟，并偶尔播放火焰环境音。 */
    default void animateTickKindling(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (state.getValue(BURN_DISTANCE) > 0) {
            for (int i = 0; i < 20; ++i) {
                double x = pos.getX() + rand.nextDouble() + rand.nextDouble() / 6.0;
                double y = pos.getY() + rand.nextDouble() + rand.nextDouble() / 6.0;
                double z = pos.getZ() + rand.nextDouble() + rand.nextDouble() / 6.0;
                level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.0, 0.0);
            }
            int smokeCount = rand.nextInt(35) + 5;
            for (int i = 0; i < smokeCount; ++i) {
                double x = pos.getX() + rand.nextDouble() + rand.nextDouble() / 6.0;
                double y = pos.getY() + rand.nextDouble() + rand.nextDouble() / 6.0;
                double z = pos.getZ() + rand.nextDouble() + rand.nextDouble() / 6.0;
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
            }
            if (rand.nextInt(64) == 0) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                        rand.nextFloat() * 0.25F + 0.75F, rand.nextFloat() + 0.5F, false);
            }
        }
    }
}
