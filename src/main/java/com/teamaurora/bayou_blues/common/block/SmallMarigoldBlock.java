package com.teamaurora.bayou_blues.common.block;

import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * 小金盏花：骨粉后 50/50 变成阳生或阴生金盏花。
 *
 * <p>逐行翻译自 1.18 {@code SmallMarigoldBlock}（父类 {@code ModifiedFlowerBlock}
 * 在本项目对应 {@link ThiccFlowerBlock}）。
 * <p>上游 {@code performBonemeal} 不检查 {@code canSurvive}——两者地面要求相同，保留原样。
 */
public class SmallMarigoldBlock extends ThiccFlowerBlock implements BonemealableBlock {
    public SmallMarigoldBlock(Supplier<MobEffect> stewEffect, int stewEffectDuration, Properties properties) {
        super(stewEffect, stewEffectDuration, properties);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (random.nextBoolean()) {
            level.setBlock(pos, FlowerBlocks.get("sunny_marigold").get().defaultBlockState(), 2);
        } else {
            level.setBlock(pos, FlowerBlocks.get("shady_marigold").get().defaultBlockState(), 2);
        }
    }
}