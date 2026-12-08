package com.teamaurora.hanami.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 杜鹃丛：可放入迷之炖菜的花（失明 8 秒），碰撞箱为 1..15 × 0..16。
 *
 * <p>1.16 父类 {@code AbnormalsFlowerBlock} 的构造是 {@code (EffectSupplier, seconds, props)}，
 * 1.20.1 原版 {@link FlowerBlock} 构造入参就是秒数（内部 ×20），直接等价。
 */
public class AzaleaBushBlock extends FlowerBlock {
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    public AzaleaBushBlock(int durationSeconds, Properties properties) {
        super(MobEffects.BLINDNESS, durationSeconds, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return SHAPE.move(offset.x, offset.y, offset.z);
    }
}
