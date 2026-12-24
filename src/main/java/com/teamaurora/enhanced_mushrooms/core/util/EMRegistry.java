package com.teamaurora.enhanced_mushrooms.core.util;

import com.mojang.datafixers.util.Pair;
import com.teamaurora.enhanced_mushrooms.common.block.EMChestBlock;
import com.teamaurora.enhanced_mushrooms.common.block.EMTrappedChestBlock;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMChestBlockEntity;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMTrappedChestBlockEntity;
import com.teamaurora.enhanced_mushrooms.common.entity.EMBoatEntity;
import com.teamaurora.enhanced_mushrooms.common.entity.EMChestBoatEntity;
import com.teamaurora.enhanced_mushrooms.common.item.EMBoatItem;
import com.teamaurora.enhanced_mushrooms.common.item.EMChestItem;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import com.teamaurora.enhanced_mushrooms.core.registry.EMEntities;
import com.teamaurora.enhanced_mushrooms.core.registry.EMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Supplier;

// 洁净室重写 Blueprint 注册基础设施，按主模组 DeferredRegister 风格实现，行为等价。
public final class EMRegistry {
    private final String modId;
    private final DeferredRegister<Block> blocks;
    private final DeferredRegister<Item> items;

    public EMRegistry(String modId) {
        this.modId = modId;
        this.blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, modId);
        this.items = DeferredRegister.create(ForgeRegistries.ITEMS, modId);
    }

    public void register(IEventBus bus) {
        this.blocks.register(bus);
        this.items.register(bus);
    }

    public static Item.Properties simpleItemProperty(int stackSize) {
        return new Item.Properties().stacksTo(stackSize);
    }

    public <B extends Block> RegistryObject<B> createBlock(String name, Supplier<? extends B> supplier) {
        RegistryObject<B> block = this.blocks.register(name, supplier);
        this.items.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public <B extends Block> RegistryObject<B> createBlockNoItem(String name, Supplier<? extends B> supplier) {
        return this.blocks.register(name, supplier);
    }

    public <B extends Block> RegistryObject<B> createFuelBlock(String name, Supplier<? extends B> supplier, int burnTime) {
        RegistryObject<B> block = this.blocks.register(name, supplier);
        this.items.register(name, () -> new EMFuelBlockItem(block.get(), burnTime, new Item.Properties()));
        return block;
    }

    public <I extends Item> RegistryObject<I> createItem(String name, Supplier<? extends I> supplier) {
        return this.items.register(name, supplier);
    }

    public Pair<RegistryObject<StandingSignBlock>, RegistryObject<WallSignBlock>> createSignBlock(
            String name, WoodType woodType, Block.Properties properties) {
        RegistryObject<StandingSignBlock> standing = this.blocks.register(name + "_sign", () -> new StandingSignBlock(properties, woodType));
        RegistryObject<WallSignBlock> wall = this.blocks.register(name + "_wall_sign", () -> new WallSignBlock(properties.lootFrom(standing), woodType));
        this.items.register(name + "_sign", () -> new SignItem(simpleItemProperty(16), standing.get(), wall.get()));
        return Pair.of(standing, wall);
    }

    public Pair<RegistryObject<CeilingHangingSignBlock>, RegistryObject<WallHangingSignBlock>> createHangingSignBlock(
            String name, WoodType woodType, Block.Properties properties) {
        RegistryObject<CeilingHangingSignBlock> ceiling = this.blocks.register(name + "_hanging_sign", () -> new CeilingHangingSignBlock(properties, woodType));
        RegistryObject<WallHangingSignBlock> wall = this.blocks.register(name + "_wall_hanging_sign", () -> new WallHangingSignBlock(properties.lootFrom(ceiling), woodType));
        this.items.register(name + "_hanging_sign", () -> new HangingSignItem(ceiling.get(), wall.get(), simpleItemProperty(16)));
        return Pair.of(ceiling, wall);
    }

    @FunctionalInterface
    public interface BEFactory {
        BlockEntity create(BlockEntityType<?> type, BlockPos pos, BlockState state);
    }

    public RegistryObject<EMChestBlock> createChestBlock(String name, String materialName, Block.Properties properties,
                                                          Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                                                          BEFactory beFactory) {
        RegistryObject<EMChestBlock> block = this.blocks.register(name,
                () -> new EMChestBlock(materialName, beType, (pos, state) -> beFactory.create(beType.get(), pos, state), properties));
        this.items.register(name, () -> new EMChestItem(block.get(), new Item.Properties(), () -> beType.get()));
        return block;
    }

    public RegistryObject<EMTrappedChestBlock> createTrappedChestBlock(String name, String materialName, Block.Properties properties,
                                                                        Supplier<BlockEntityType<? extends ChestBlockEntity>> beType,
                                                                        BEFactory beFactory) {
        RegistryObject<EMTrappedChestBlock> block = this.blocks.register(name,
                () -> new EMTrappedChestBlock(materialName, beType, (pos, state) -> beFactory.create(beType.get(), pos, state), properties));
        this.items.register(name, () -> new EMChestItem(block.get(), new Item.Properties(), () -> beType.get()));
        return block;
    }

    public RegistryObject<Item> createBoatItem(String name, Supplier<EntityType<EMBoatEntity>> entityType, Supplier<Item> dropItem, Supplier<Item> plankItem) {
        return this.items.register(name, () -> new EMBoatItem<>(entityType,
                (type, level, x, y, z) -> new EMBoatEntity(type, level, x, y, z, dropItem, plankItem), simpleItemProperty(1)));
    }

    public Pair<RegistryObject<Item>, RegistryObject<Item>> createBoatAndChestBoatItem(String wood) {
        Supplier<Item> planks = () -> EMBlocks.MUSHROOM_PLANKS.get().asItem();
        RegistryObject<Item> boat = this.items.register(wood + "_boat", () -> new EMBoatItem<>(
                () -> EMEntities.MUSHROOM_BOAT.get(),
                (type, level, x, y, z) -> new EMBoatEntity(type, level, x, y, z, () -> EMItems.MUSHROOM_BOAT.getFirst().get(), planks),
                simpleItemProperty(1)));
        RegistryObject<Item> chestBoat = this.items.register(wood + "_chest_boat", () -> new EMBoatItem<>(
                () -> EMEntities.MUSHROOM_CHEST_BOAT.get(),
                (type, level, x, y, z) -> new EMChestBoatEntity(type, level, x, y, z, () -> EMItems.MUSHROOM_BOAT.getSecond().get(), planks),
                simpleItemProperty(1)));
        return Pair.of(boat, chestBoat);
    }

    public static final class EMFuelBlockItem extends BlockItem {
        private final int burnTime;

        public EMFuelBlockItem(Block block, int burnTime, Properties properties) {
            super(block, properties);
            this.burnTime = burnTime;
        }

        @Override
        public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
            return this.burnTime;
        }
    }
}
