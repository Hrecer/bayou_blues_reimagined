package com.teamaurora.hanami.common.util;

import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 1.16.5 Blueprint {@code BlockSubRegistryHelper} 的自研等价件（只保留 Hanami 用到的注册方法）。
 *
 * <p>1.20.1 的 {@code Item.Properties} 没有 {@code tab()}：物品注册与创造页归属彻底解耦，
 * 创造页内容统一在 {@code CreativeModeTab.displayItems} 里按注册顺序填充（§2.1）。因此
 * {@code createCompatBlock} 的物品<b>恒注册</b>，{@code modId} 只决定它是否出现在创造页
 * ——等价 1.16 的 {@code createCompatBlock}（mod 未加载时 group 传 null，物品仍存在）。
 */
public final class HanamiBlockUtils {

    private static final Map<RegistryObject<? extends Item>, String> COMPAT_ITEM_MODS = new HashMap<>();

    private HanamiBlockUtils() {}

    /** 方块 + 同名 BlockItem。 */
    public static <B extends Block> RegistryObject<B> createBlock(String name, Supplier<? extends B> supplier) {
        RegistryObject<B> block = HanamiBlocks.BLOCKS.register(name, supplier);
        HanamiBlocks.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    /** 只有方块、无物品（盆栽、蛋糕本体等）。 */
    public static <B extends Block> RegistryObject<B> createBlockNoItem(String name, Supplier<? extends B> supplier) {
        return HanamiBlocks.BLOCKS.register(name, supplier);
    }

    /** 兼容方块：方块与物品恒注册，创造页展示由 {@link #isAvailableForTab} 按 modId 控制。 */
    public static <B extends Block> RegistryObject<B> createCompatBlock(String modId, String name, Supplier<? extends B> supplier) {
        RegistryObject<B> block = HanamiBlocks.BLOCKS.register(name, supplier);
        RegistryObject<BlockItem> item = HanamiBlocks.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        COMPAT_ITEM_MODS.put(item, modId);
        return block;
    }

    /** 该方块物品是否应出现在创造页（非兼容方块恒为 true）。 */
    public static boolean isAvailableForTab(RegistryObject<? extends Item> item) {
        String modId = COMPAT_ITEM_MODS.get(item);
        return modId == null || ModList.get().isLoaded(modId);
    }
}
