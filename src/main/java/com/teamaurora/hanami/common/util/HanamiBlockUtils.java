package com.teamaurora.hanami.common.util;

import com.teamaurora.bayou_blues.core.registry.BlockFactory;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * 1.16.5 Blueprint {@code BlockSubRegistryHelper} 的自研等价件（只保留 Hanami 用到的注册方法）。
 * 物品注册与创造页归属解耦，统一用 {@link #createBlock} / {@link #createBlockNoItem}。
 */
public final class HanamiBlockUtils {

    /** 方块 + 同名 BlockItem。 */
    public static <B extends Block> RegistryObject<B> createBlock(String name, Supplier<? extends B> supplier) {
        return BlockFactory.block(HanamiBlocks.BLOCKS, HanamiBlocks.ITEMS, name, supplier);
    }

    /** 只有方块、无物品（盆栽、蛋糕本体等）。 */
    public static <B extends Block> RegistryObject<B> createBlockNoItem(String name, Supplier<? extends B> supplier) {
        return BlockFactory.noItem(HanamiBlocks.BLOCKS, name, supplier);
    }
}
