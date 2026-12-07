package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 花瓣地毯：下方为空时，生物踩上去会掉落（踩踏即碎）。
 * 保持主模组自有实现（选二：不与普通树叶毯一起并入 Quark 类，保留原有属性手感）。
 */
public class BlossomCarpetBlock extends LeafCarpetBlock {
    public BlossomCarpetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isEmptyBlock(pos.below())
                && entity instanceof LivingEntity
                && entity.getY() < (double) pos.getY()
                && entity.getType() != EntityType.BEE
                && entity.getType() != EntityType.PARROT) {
            level.destroyBlock(pos, false);
        }
    }
}
