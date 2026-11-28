package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.CoffeeShrubBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 咖啡子系统的方块注册。目前只有一个方块：咖啡灌木。
 *
 * <p>属性 {@code copy(Blocks.WHEAT)} —— 与原版作物一致（作物就应当这么建方块属性）。
 * 物品形态由 {@link FlowerBlocks#createBlock} 一并注册。
 */
public final class CoffeeBlocks {

    private CoffeeBlocks() {
    }

    static void register() {
        FlowerBlocks.COFFEE_SHRUB = FlowerBlocks.createBlock("coffee_shrub",
                () -> new CoffeeShrubBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)
                        .sound(SoundType.CROP)));
    }
}