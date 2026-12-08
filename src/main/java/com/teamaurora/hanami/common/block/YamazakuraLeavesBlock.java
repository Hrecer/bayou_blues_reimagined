package com.teamaurora.hanami.common.block;

import com.teamaurora.hanami.core.registry.HanamiParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 山樱叶：在 {@link LeavesBlock} 基础上每 tick 按概率飘落花瓣粒子。
 *
 * <p>概率：60 基准；下雨/雷雨 −15；满月（{@code getMoonBrightness()==1.0}）−30；
 * 仅当正下方是空气时生成。风速：雨 +0.05、满月 +0.1。1.16 原类只额外覆写
 * {@code animateTick}，其余全部继承原版叶（DISTANCE/PERSISTENT/WATERLOGGED 由原版初始化）。
 */
public class YamazakuraLeavesBlock extends LeavesBlock {

    public YamazakuraLeavesBlock(Properties properties) {
        super(properties);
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
