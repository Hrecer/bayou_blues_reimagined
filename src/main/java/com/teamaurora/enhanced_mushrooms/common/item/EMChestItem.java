package com.teamaurora.enhanced_mushrooms.common.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;
import org.violetmoon.zeta.client.SimpleWithoutLevelRenderer;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EMChestItem extends BlockItem {
    private final Supplier<BlockEntityType<?>> beType;

    public EMChestItem(Block block, Properties properties, Supplier<BlockEntityType<?>> beType) {
        super(block, properties);
        this.beType = beType;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return 300;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer bewlr;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.bewlr == null) {
                    this.bewlr = new SimpleWithoutLevelRenderer(EMChestItem.this.beType.get(), EMChestItem.this.getBlock().defaultBlockState());
                }
                return this.bewlr;
            }
        }));
    }
}
