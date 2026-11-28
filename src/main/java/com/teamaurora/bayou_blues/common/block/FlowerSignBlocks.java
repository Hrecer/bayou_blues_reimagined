package com.teamaurora.bayou_blues.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * Abundance 自定义告示牌方块。
 * 原版 StandingSignBlock/WallSignBlock 的 newBlockEntity 写死为 SignBlockEntity，
 * 而 1.20.1 会在方块实体入区时校验 getType().isValid(state)，原版 sign 类型的
 * validBlocks 不含我们的告示牌，因此必须自持 BE 类型（在注册阶段通过
 * registerSignBlockEntities 把我们的方块加进 minecraft:sign 的 validBlocks）。
 */
public final class FlowerSignBlocks {

    private FlowerSignBlocks() {}

    public static class StandingSign extends StandingSignBlock {
        public StandingSign(Properties properties, WoodType woodType) {
            super(properties, woodType);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SignBlockEntity(pos, state);
        }
    }

    public static class WallSign extends WallSignBlock {
        public WallSign(Properties properties, WoodType woodType) {
            super(properties, woodType);
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new SignBlockEntity(pos, state);
        }
    }
}
