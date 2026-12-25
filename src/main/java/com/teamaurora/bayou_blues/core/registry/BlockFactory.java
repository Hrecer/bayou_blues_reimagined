package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.item.FlowerChestItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 方块 + 物品注册的统一工厂（D9）。各模块把私有 createBlock 系列委托到这里，
 * 消除重复的 "BLOCKS.register + ITEMS.register(BlockItem)" 脚手架。
 *
 * <p>调用方须传入自己的 {@link DeferredRegister}（保持各模块 DeferredRegister 实例不变，
 * 从而不改变注册条目归属与顺序）。{@code fuel} 的 burnTime 为原始数值；非可燃方块直接走
 * {@code block}。
 */
public final class BlockFactory {

    private BlockFactory() {}

    /** 方块 + 同名普通 BlockItem。 */
    public static <B extends Block> RegistryObject<B> block(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                            String name, Supplier<? extends B> supplier) {
        RegistryObject<B> block = blocks.register(name, supplier);
        items.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    /** 只有方块、无物品（盆栽等）。 */
    public static <B extends Block> RegistryObject<B> noItem(DeferredRegister<Block> blocks,
                                                             String name, Supplier<? extends B> supplier) {
        return blocks.register(name, supplier);
    }

    /**
     * 方块 + 覆写 {@link Item#getBurnTime} 的物品。{@code burnTime <= 0} 时不覆写（等价于普通 {@link #block}）。
     * 所有 fuel 方块物品统一使用单一 {@link FuelBlockItem} 实现类（行为等价于原先各处匿名 BlockItem 子类）。
     */
    public static <B extends Block> RegistryObject<B> fuel(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                           String name, Supplier<? extends B> supplier, int burnTime) {
        RegistryObject<B> block = blocks.register(name, supplier);
        if (burnTime <= 0) {
            items.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        } else {
            items.register(name, () -> new FuelBlockItem(block.get(), burnTime, new Item.Properties()));
        }
        return block;
    }

    /** 方块 + 箱子物品（{@link FlowerChestItem}）。 */
    public static <B extends Block> RegistryObject<B> chest(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                            String name, Supplier<? extends B> supplier,
                                                            Supplier<BlockEntityType<?>> beType) {
        RegistryObject<B> block = blocks.register(name, supplier);
        items.register(name, () -> new FlowerChestItem(block.get(), new Item.Properties(), beType));
        return block;
    }

    /** 统一的可燃方块物品类。 */
    public static final class FuelBlockItem extends BlockItem {
        private final int burnTime;

        public FuelBlockItem(Block block, int burnTime, Properties properties) {
            super(block, properties);
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
            return this.burnTime;
        }
    }
}
