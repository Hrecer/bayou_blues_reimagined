package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMBeehiveBlockEntity;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMChestBlockEntity;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMChiseledBookShelfBlockEntity;
import com.teamaurora.enhanced_mushrooms.common.blockentity.EMTrappedChestBlockEntity;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.bayou_blues.common.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class EMBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, EnhancedMushrooms.MOD_ID);

    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> MUSHROOM_CHEST = chestType("mushroom_chest", "mushroom_chest", false);
    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> TRAPPED_MUSHROOM_CHEST = chestType("trapped_mushroom_chest", "mushroom_trapped_chest", true);
    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> BROWN_MUSHROOM_CHEST = chestType("brown_mushroom_chest", "brown_mushroom_chest", false);
    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> TRAPPED_BROWN_MUSHROOM_CHEST = chestType("trapped_brown_mushroom_chest", "brown_mushroom_trapped_chest", true);
    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> GLOWSHROOM_CHEST = chestType("glow_shroom_chest", "glow_shroom_chest", false);
    public static final Supplier<BlockEntityType<? extends ChestBlockEntity>> TRAPPED_GLOWSHROOM_CHEST = chestType("trapped_glow_shroom_chest", "glow_shroom_trapped_chest", true);

    public static final Supplier<BlockEntityType<EMChiseledBookShelfBlockEntity>> CHISELED_BOOKSHELF = BLOCK_ENTITIES.register("chiseled_bookshelf",
            () -> BlockEntityType.Builder.of(EMChiseledBookShelfBlockEntity::new,
                    block("chiseled_mushroom_bookshelf")).build(null));

    public static Supplier<BlockEntityType<?>> MUSHROOM_BEEHIVE;
    public static Supplier<BlockEntityType<?>> BROWN_MUSHROOM_BEEHIVE;
    public static Supplier<BlockEntityType<?>> GLOWSHROOM_BEEHIVE;

    private static Block block(String path) {
        Block block = ForgeRegistries.BLOCKS.getValue(ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, path));
        if (block == null) throw new IllegalStateException("Missing required block bayou_blues:" + path);
        return block;
    }

    private static Supplier<BlockEntityType<? extends ChestBlockEntity>> chestType(
            String name, String blockPath, boolean trapped) {
        AtomicReference<BlockEntityType<? extends ChestBlockEntity>> type = new AtomicReference<>();
        BiFunction<BlockPos, BlockState, ? extends EMChestBlockEntity> factory = trapped
                ? (pos, state) -> new EMTrappedChestBlockEntity(type.get(), pos, state)
                : (pos, state) -> new EMChestBlockEntity(type.get(), pos, state);
        BLOCK_ENTITIES.register(name, () -> {
            BlockEntityType<EMChestBlockEntity> created = BlockEntityType.Builder.of(
                    (BlockEntityType.BlockEntitySupplier<EMChestBlockEntity>) factory::apply, block(blockPath)).build(null);
            type.set(created);
            return created;
        });
        return type::get;
    }

    public static void registerBeehives() {
        if (!ModUtil.isModLoaded(CompatMods.BUZZIER_BEES)) return;
        MUSHROOM_BEEHIVE = beehiveType("mushroom_beehive", "mushroom_beehive");
        BROWN_MUSHROOM_BEEHIVE = beehiveType("brown_mushroom_beehive", "brown_mushroom_beehive");
        GLOWSHROOM_BEEHIVE = beehiveType("glow_shroom_beehive", "glow_shroom_beehive");
    }

    private static Supplier<BlockEntityType<?>> beehiveType(String name, String blockPath) {
        AtomicReference<BlockEntityType<?>> type = new AtomicReference<>();
        BiFunction<BlockPos, BlockState, ? extends EMBeehiveBlockEntity> factory = (pos, state) -> new EMBeehiveBlockEntity(pos, state) {
            @Override
            protected BlockEntityType<?> beType() {
                return type.get();
            }
        };
        BLOCK_ENTITIES.register(name, () -> {
            BlockEntityType<?> created = BlockEntityType.Builder.of(
                    (BlockEntityType.BlockEntitySupplier<EMBeehiveBlockEntity>) factory::apply, block(blockPath)).build(null);
            type.set(created);
            return created;
        });
        return type::get;
    }
}
