package com.teamaurora.fruitful.core.registry;

import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 方块注册器（F1 骨架：内容在 F2 填充）。
 * <p>
 * {@link #ITEMS} 与 {@link FruitfulItems#ITEMS} 是同一个注册器实例——方块对应的 BlockItem
 * 与原版一样落在物品注册表，主类只注册一次（{@code FruitfulItems.ITEMS}）。
 */
public class FruitfulBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Fruitful.MODID);
    public static final DeferredRegister<Item> ITEMS = FruitfulItems.ITEMS;
}
