package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * 方块注册表总入口。P1 建骨架，P2 填木材，P3 填 Quark 木制品/箱子/告示牌/蜂箱。
 */
public class FlowerBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, BayouBlues.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, BayouBlues.MOD_ID);

    /** 注册名 → 方块 的 O(1) 索引，在 {@link #registerAll()} 末尾一次性构建（D12）。 */
    private static final java.util.Map<String, RegistryObject<Block>> BY_NAME = new java.util.HashMap<>();

    // P3 方块字段（由 FlowerCompatBlocks 填充）
    public static RegistryObject<Block> JACARANDA_CHEST;
    public static RegistryObject<Block> JACARANDA_TRAPPED_CHEST;
    public static RegistryObject<Block> REDBUD_CHEST;
    public static RegistryObject<Block> REDBUD_TRAPPED_CHEST;
    public static RegistryObject<Block> JACARANDA_BEEHIVE;
    public static RegistryObject<Block> REDBUD_BEEHIVE;

    // P4 字段（薰衣草方块本身无物品，但其它逻辑要引用）
    public static RegistryObject<Block> LAVENDER;
    public static RegistryObject<Block> TALL_LAVENDER;
    public static RegistryObject<Block> TALL_MARIGOLD;

    /** 咖啡灌木（咖啡子系统）：4 阶段作物，物品形态由 {@code createBlock} 一并注册。 */
    public static RegistryObject<Block> COFFEE_SHRUB;

    /**
     * 在 mod 构造器里调用一次：先登记 P2 木材，再登记 P3。
     * 必须在 {@code BLOCKS.register(modEventBus)} 之前调用。
     */
    public static void registerAll() {
        FlowerWoodBlocks.register();
        FlowerCompatBlocks.register();
        FlowerPlantBlocks.register();
        CoffeeBlocks.register();
        BY_NAME.clear();
        for (RegistryObject<Block> block : BLOCKS.getEntries()) {
            BY_NAME.put(block.getId().getPath(), block);
        }
    }

    public static RegistryObject<Block> createBlock(String name, Supplier<? extends Block> supplier) {
        return BlockFactory.block(BLOCKS, ITEMS, name, supplier);
    }

    public static RegistryObject<Block> createBlockNoItem(String name, Supplier<? extends Block> supplier) {
        return BlockFactory.noItem(BLOCKS, name, supplier);
    }

    /** 按注册名查方块（O(1) 索引；未知名仍抛 {@link IllegalStateException}）。 */
    public static RegistryObject<Block> get(String name) {
        RegistryObject<Block> block = BY_NAME.get(name);
        if (block == null) {
            throw new IllegalStateException("Unknown flower block: " + name);
        }
        return block;
    }

    /**
     * 花盆必须登记进原版花盆方块，否则盆栽放下后变成"空盆"。
     * 在 commonSetup 里调用。
     */
    public static void registerFlowerPots() {
        for (RegistryObject<Block> block : BLOCKS.getEntries()) {
            if (block.get() instanceof FlowerPotBlock flowerPot) {
                ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(
                        Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(flowerPot.getContent())), block);
            }
        }
    }
}
