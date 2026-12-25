package com.teamaurora.bayou_blues.common.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 箱子物品：原版对 builtin/entity 物品模型的 BEWLR 分发只认原版三种箱子方块，
 * 自定义箱子必须自己提供 IClientItemExtensions。渲染器复用 Zeta 的
 * SimpleWithoutLevelRenderer（伪造方块实体，带该物品的方块状态 → 该 BE 类型注册的
 * ChestSkinRenderer，贴图取 quark:quark_variant_chests/{type}/*）。
 */
public class FlowerChestItem extends BlockItem {

    private final Supplier<BlockEntityType<?>> beType;

    public FlowerChestItem(Block block, Properties properties, Supplier<BlockEntityType<?>> beType) {
        super(block, properties);
        this.beType = beType;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return 300;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // DistExecutor 保证匿名类（引用客户端类）只在客户端加载
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer bewlr;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.bewlr == null) {
                    this.bewlr = new org.violetmoon.zeta.client.SimpleWithoutLevelRenderer(
                            FlowerChestItem.this.beType.get(), FlowerChestItem.this.getBlock().defaultBlockState());
                }
                return this.bewlr;
            }
        }));
    }
}
