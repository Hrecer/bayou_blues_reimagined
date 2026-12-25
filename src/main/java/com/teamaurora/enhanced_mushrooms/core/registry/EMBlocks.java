package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.mojang.datafixers.util.Pair;
import com.teamaurora.enhanced_mushrooms.common.block.EMBeehiveBlock;
import com.teamaurora.enhanced_mushrooms.common.block.EMChestBlock;
import com.teamaurora.enhanced_mushrooms.common.block.EMChiseledBookShelfBlock;
import com.teamaurora.enhanced_mushrooms.common.block.EMTrappedChestBlock;
import com.teamaurora.enhanced_mushrooms.common.block.StrippableLogBlock;
import com.teamaurora.enhanced_mushrooms.common.block.MushroomStemBlock;
import com.teamaurora.enhanced_mushrooms.core.util.EMRegistry;
import com.teamaurora.enhanced_mushrooms.core.util.EMUtil;
import com.teamaurora.enhanced_mushrooms.core.util.EMWoodProperties;
import com.teamaurora.enhanced_mushrooms.common.block.MushroomStemBlock;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.integration.farmers_delight.EMFDCompat;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;
import org.violetmoon.quark.content.building.block.WoodPostBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

public class EMBlocks {
    public static final EMRegistry HELPER = EnhancedMushrooms.REGISTRY_HELPER;
    public static final EMRegistry VANILLA_HELPER = EnhancedMushrooms.VANILLA_HELPER;

    public static final RegistryObject<Block> STRIPPED_MUSHROOM_STEM = HELPER.createBlock("stripped_mushroom_stem", ()->new RotatedPillarBlock(EMProperties.MUSHROOM.log()));
    public static final RegistryObject<Block> STRIPPED_MUSHROOM_HYPHAE = HELPER.createBlock("stripped_mushroom_hyphae", ()->new RotatedPillarBlock(EMProperties.MUSHROOM.log()));
    public static final RegistryObject<Block> MUSHROOM_STEM = VANILLA_HELPER.createBlockNoItem("mushroom_stem", ()->new MushroomStemBlock(STRIPPED_MUSHROOM_STEM, EMProperties.MUSHROOM.log()));
    public static final RegistryObject<Block> MUSHROOM_HYPHAE = HELPER.createBlock("mushroom_hyphae", ()->new StrippableLogBlock(STRIPPED_MUSHROOM_HYPHAE, EMProperties.MUSHROOM.log()));
    public static final RegistryObject<Block> MUSHROOM_PLANKS = HELPER.createBlock("mushroom_planks", ()->new Block(EMProperties.MUSHROOM.planks()));
    public static final RegistryObject<Block> MUSHROOM_STAIRS = HELPER.createBlock("mushroom_stairs", ()->new StairBlock(()->MUSHROOM_PLANKS.get().defaultBlockState(), EMProperties.MUSHROOM.planks()));
    public static final RegistryObject<Block> MUSHROOM_SLAB = HELPER.createBlock("mushroom_slab", ()->new SlabBlock(EMProperties.MUSHROOM.planks()));
    public static final RegistryObject<Block> MUSHROOM_PRESSURE_PLATE = HELPER.createBlock("mushroom_pressure_plate", ()->new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, EMProperties.MUSHROOM.pressurePlate(), EMProperties.MUSHROOM_BLOCK_SET));
    public static final RegistryObject<Block> MUSHROOM_BUTTON = HELPER.createBlock("mushroom_button", ()->new ButtonBlock(EMProperties.MUSHROOM.button(), EMProperties.MUSHROOM_BLOCK_SET, 30, true));
    public static final RegistryObject<Block> MUSHROOM_FENCE = HELPER.createFuelBlock("mushroom_fence", ()->new FenceBlock(EMProperties.MUSHROOM.planks()), 300);
    public static final RegistryObject<Block> MUSHROOM_FENCE_GATE = HELPER.createFuelBlock("mushroom_fence_gate", ()->new FenceGateBlock(EMProperties.MUSHROOM.planks(), EMProperties.MUSHROOM_WOOD_TYPE), 300);
    public static final RegistryObject<Block> MUSHROOM_DOOR = HELPER.createBlock("mushroom_door", ()->new DoorBlock(EMProperties.MUSHROOM.door(), EMProperties.MUSHROOM_BLOCK_SET));
    public static final RegistryObject<Block> MUSHROOM_TRAPDOOR = HELPER.createBlock("mushroom_trapdoor", ()->new TrapDoorBlock(EMProperties.MUSHROOM.trapdoor(), EMProperties.MUSHROOM_BLOCK_SET));
    public static final Pair<RegistryObject<StandingSignBlock>, RegistryObject<WallSignBlock>> MUSHROOM_SIGNS = HELPER.createSignBlock("mushroom", EMProperties.MUSHROOM_WOOD_TYPE, EMProperties.MUSHROOM.sign());
    public static final Pair<RegistryObject<CeilingHangingSignBlock>, RegistryObject<WallHangingSignBlock>> MUSHROOM_HANGING_SIGNS = HELPER.createHangingSignBlock("mushroom", EMProperties.MUSHROOM_WOOD_TYPE, EMProperties.MUSHROOM.hangingSign());

    public static final RegistryObject<Block> MUSHROOM_BOARDS = HELPER.createFuelBlock("mushroom_boards", () -> new RotatedPillarBlock(EMProperties.MUSHROOM.planks()), 300);
    public static final RegistryObject<Block> MUSHROOM_BOOKSHELF = HELPER.createFuelBlock("mushroom_bookshelf", ()->new Block(EMProperties.MUSHROOM.bookshelf()), 300);
    public static final RegistryObject<Block> CHISELED_MUSHROOM_BOOKSHELF = HELPER.createFuelBlock("chiseled_mushroom_bookshelf", ()->new EMChiseledBookShelfBlock(EMProperties.MUSHROOM.chiseledBookshelf()), 300);
    public static final RegistryObject<Block> MUSHROOM_LADDER = HELPER.createFuelBlock("mushroom_ladder", ()->new LadderBlock(EMProperties.MUSHROOM.ladder()), 300);
    public static RegistryObject<Block> MUSHROOM_BEEHIVE;
    public static final RegistryObject<EMChestBlock> MUSHROOM_CHEST = HELPER.createChestBlock("mushroom_chest", "mushroom", EMProperties.MUSHROOM.chest(),
            EMBlockEntities.MUSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMChestBlockEntity(type, pos, state));
    public static final RegistryObject<EMTrappedChestBlock> TRAPPED_MUSHROOM_CHEST = HELPER.createTrappedChestBlock("mushroom_trapped_chest", "mushroom", EMProperties.MUSHROOM.chest(),
            EMBlockEntities.TRAPPED_MUSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMTrappedChestBlockEntity(type, pos, state));
    public static final RegistryObject<Block> MUSHROOM_CABINET = HELPER.createFuelBlock("mushroom_cabinet", EMFDCompat.CABINET_SUPPLIER, 300);

    public static final RegistryObject<Block> VERTICAL_MUSHROOM_PLANKS = HELPER.createFuelBlock("vertical_mushroom_planks", ()->new Block(EMProperties.MUSHROOM.planks()), 300);
    public static final RegistryObject<Block> MUSHROOM_VERTICAL_SLAB = HELPER.createFuelBlock("mushroom_vertical_slab", ()->new VerticalSlabBlock(()->MUSHROOM_PLANKS.get(), EMProperties.MUSHROOM.planks()), 150);
    public static final RegistryObject<Block> MUSHROOM_POST = HELPER.createFuelBlock("mushroom_post", ()->new WoodPostBlock(null, MUSHROOM_FENCE.get(), "", SoundType.WOOD), 300);
    public static final RegistryObject<Block> STRIPPED_MUSHROOM_POST = HELPER.createFuelBlock("stripped_mushroom_post", ()->new WoodPostBlock(null, MUSHROOM_FENCE.get(), "stripped_", SoundType.WOOD), 300);

    public static final RegistryObject<Block> STRIPPED_BROWN_MUSHROOM_STEM = HELPER.createBlock("stripped_brown_mushroom_stem", ()->new RotatedPillarBlock(EMProperties.BROWN.log()));
    public static final RegistryObject<Block> STRIPPED_BROWN_MUSHROOM_HYPHAE = HELPER.createBlock("stripped_brown_mushroom_hyphae", ()->new RotatedPillarBlock(EMProperties.BROWN.log()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_STEM = HELPER.createBlockNoItem("brown_mushroom_stem", ()->new MushroomStemBlock(STRIPPED_BROWN_MUSHROOM_STEM, EMProperties.BROWN.log()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_HYPHAE = HELPER.createBlock("brown_mushroom_hyphae", ()->new StrippableLogBlock(STRIPPED_BROWN_MUSHROOM_HYPHAE, EMProperties.BROWN.log()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_PLANKS = HELPER.createBlock("brown_mushroom_planks", ()->new Block(EMProperties.BROWN.planks()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_STAIRS = HELPER.createBlock("brown_mushroom_stairs", ()->new StairBlock(()->BROWN_MUSHROOM_PLANKS.get().defaultBlockState(), EMProperties.BROWN.planks()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_SLAB = HELPER.createBlock("brown_mushroom_slab", ()->new SlabBlock(EMProperties.BROWN.planks()));
    public static final RegistryObject<Block> BROWN_MUSHROOM_PRESSURE_PLATE = HELPER.createBlock("brown_mushroom_pressure_plate", ()->new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, EMProperties.BROWN.pressurePlate(), EMProperties.BROWN_BLOCK_SET));
    public static final RegistryObject<Block> BROWN_MUSHROOM_BUTTON = HELPER.createBlock("brown_mushroom_button", ()->new ButtonBlock(EMProperties.BROWN.button(), EMProperties.BROWN_BLOCK_SET, 30, true));
    public static final RegistryObject<Block> BROWN_MUSHROOM_FENCE = HELPER.createFuelBlock("brown_mushroom_fence", ()->new FenceBlock(EMProperties.BROWN.planks()), 300);
    public static final RegistryObject<Block> BROWN_MUSHROOM_FENCE_GATE = HELPER.createFuelBlock("brown_mushroom_fence_gate", ()->new FenceGateBlock(EMProperties.BROWN.planks(), EMProperties.BROWN_WOOD_TYPE), 300);
    public static final RegistryObject<Block> BROWN_MUSHROOM_DOOR = HELPER.createBlock("brown_mushroom_door", ()->new DoorBlock(EMProperties.BROWN.door(), EMProperties.BROWN_BLOCK_SET));
    public static final RegistryObject<Block> BROWN_MUSHROOM_TRAPDOOR = HELPER.createBlock("brown_mushroom_trapdoor", ()->new TrapDoorBlock(EMProperties.BROWN.trapdoor(), EMProperties.BROWN_BLOCK_SET));
    public static final Pair<RegistryObject<StandingSignBlock>, RegistryObject<WallSignBlock>> BROWN_MUSHROOM_SIGNS = HELPER.createSignBlock("brown_mushroom", EMProperties.BROWN_WOOD_TYPE, EMProperties.BROWN.sign());

    public static final RegistryObject<Block> BROWN_MUSHROOM_BOOKSHELF = HELPER.createFuelBlock("brown_mushroom_bookshelf", ()->new Block(EMProperties.BROWN.bookshelf()), 300);
    public static final RegistryObject<Block> BROWN_MUSHROOM_LADDER = HELPER.createFuelBlock("brown_mushroom_ladder", ()->new LadderBlock(EMProperties.BROWN.ladder()), 300);
    public static final RegistryObject<EMChestBlock> BROWN_MUSHROOM_CHEST = HELPER.createChestBlock("brown_mushroom_chest", "brown_mushroom", EMProperties.BROWN.chest(),
            EMBlockEntities.BROWN_MUSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMChestBlockEntity(type, pos, state));
    public static final RegistryObject<EMTrappedChestBlock> TRAPPED_BROWN_MUSHROOM_CHEST = HELPER.createTrappedChestBlock("brown_mushroom_trapped_chest", "brown_mushroom", EMProperties.BROWN.chest(),
            EMBlockEntities.TRAPPED_BROWN_MUSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMTrappedChestBlockEntity(type, pos, state));
    public static final RegistryObject<Block> BROWN_MUSHROOM_CABINET = HELPER.createFuelBlock("brown_mushroom_cabinet", EMFDCompat.CABINET_SUPPLIER, 300);
    public static RegistryObject<Block> BROWN_MUSHROOM_BEEHIVE;

    public static final RegistryObject<Block> VERTICAL_BROWN_MUSHROOM_PLANKS = HELPER.createFuelBlock("vertical_brown_mushroom_planks", ()->new Block(EMProperties.BROWN.planks()), 300);
    public static final RegistryObject<Block> BROWN_MUSHROOM_VERTICAL_SLAB = HELPER.createFuelBlock("brown_mushroom_vertical_slab", ()->new VerticalSlabBlock(()->BROWN_MUSHROOM_PLANKS.get(), EMProperties.BROWN.planks()), 150);
    public static final RegistryObject<Block> BROWN_MUSHROOM_POST = HELPER.createFuelBlock("brown_mushroom_post", ()->new WoodPostBlock(null, BROWN_MUSHROOM_FENCE.get(), "", SoundType.WOOD), 300);
    public static final RegistryObject<Block> STRIPPED_BROWN_MUSHROOM_POST = HELPER.createFuelBlock("stripped_brown_mushroom_post", ()->new WoodPostBlock(null, BROWN_MUSHROOM_FENCE.get(), "stripped_", SoundType.WOOD), 300);

    public static final RegistryObject<Block> STRIPPED_GLOWSHROOM_STEM = HELPER.createBlock("stripped_glow_shroom_stem", ()->new RotatedPillarBlock(EMProperties.GLOWSHROOM.log()));
    public static final RegistryObject<Block> STRIPPED_GLOWSHROOM_HYPHAE = HELPER.createBlock("stripped_glow_shroom_hyphae", ()->new RotatedPillarBlock(EMProperties.GLOWSHROOM.log()));
    public static final RegistryObject<Block> GLOWSHROOM_HYPHAE = HELPER.createBlock("glow_shroom_hyphae", ()->new StrippableLogBlock(STRIPPED_GLOWSHROOM_HYPHAE, EMProperties.GLOWSHROOM.log()));
    public static final RegistryObject<Block> GLOWSHROOM_PLANKS = HELPER.createBlock("glow_shroom_planks", ()->new Block(EMProperties.GLOWSHROOM.planks()));
    public static final RegistryObject<Block> GLOWSHROOM_STAIRS = HELPER.createBlock("glow_shroom_stairs", ()->new StairBlock(()->GLOWSHROOM_PLANKS.get().defaultBlockState(), EMProperties.GLOWSHROOM.planks()));
    public static final RegistryObject<Block> GLOWSHROOM_SLAB = HELPER.createBlock("glow_shroom_slab", ()->new SlabBlock(EMProperties.GLOWSHROOM.planks()));
    public static final RegistryObject<Block> GLOWSHROOM_PRESSURE_PLATE = HELPER.createBlock("glow_shroom_pressure_plate", ()->new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, EMProperties.GLOWSHROOM.pressurePlate(), EMProperties.GLOWSHROOM_BLOCK_SET));
    public static final RegistryObject<Block> GLOWSHROOM_BUTTON = HELPER.createBlock("glow_shroom_button", ()->new ButtonBlock(EMProperties.GLOWSHROOM.button(), EMProperties.GLOWSHROOM_BLOCK_SET, 30, true));
    public static final RegistryObject<Block> GLOWSHROOM_FENCE = HELPER.createFuelBlock("glow_shroom_fence", ()->new FenceBlock(EMProperties.GLOWSHROOM.planks()), 300);
    public static final RegistryObject<Block> GLOWSHROOM_FENCE_GATE = HELPER.createFuelBlock("glow_shroom_fence_gate", ()->new FenceGateBlock(EMProperties.GLOWSHROOM.planks(), EMProperties.GLOWSHROOM_WOOD_TYPE), 300);
    public static final RegistryObject<Block> GLOWSHROOM_DOOR = HELPER.createBlock("glow_shroom_door", ()->new DoorBlock(EMProperties.GLOWSHROOM.door(), EMProperties.GLOWSHROOM_BLOCK_SET));
    public static final RegistryObject<Block> GLOWSHROOM_TRAPDOOR = HELPER.createBlock("glow_shroom_trapdoor", ()->new TrapDoorBlock(EMProperties.GLOWSHROOM.trapdoor(), EMProperties.GLOWSHROOM_BLOCK_SET));
    public static final Pair<RegistryObject<StandingSignBlock>, RegistryObject<WallSignBlock>> GLOWSHROOM_SIGNS = HELPER.createSignBlock("glow_shroom", EMProperties.GLOWSHROOM_WOOD_TYPE, EMProperties.GLOWSHROOM.sign());

    public static final RegistryObject<Block> VERTICAL_GLOWSHROOM_PLANKS = HELPER.createFuelBlock("vertical_glow_shroom_planks", ()->new Block(EMProperties.GLOWSHROOM.planks()), 300);
    public static final RegistryObject<Block> GLOWSHROOM_VERTICAL_SLAB = HELPER.createFuelBlock("glow_shroom_vertical_slab", ()->new VerticalSlabBlock(()->GLOWSHROOM_PLANKS.get(), EMProperties.GLOWSHROOM.planks()), 150);
    public static final RegistryObject<Block> GLOWSHROOM_BOOKSHELF = HELPER.createFuelBlock("glow_shroom_bookshelf", ()->new Block(EMProperties.GLOWSHROOM.bookshelf()), 300);
    public static final RegistryObject<Block> GLOWSHROOM_LADDER = HELPER.createFuelBlock("glow_shroom_ladder", ()->new LadderBlock(EMProperties.GLOWSHROOM.ladder()), 300);
    public static final RegistryObject<EMChestBlock> GLOWSHROOM_CHEST = HELPER.createChestBlock("glow_shroom_chest", "glow_shroom", EMProperties.GLOWSHROOM.chest(),
            EMBlockEntities.GLOWSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMChestBlockEntity(type, pos, state));
    public static final RegistryObject<EMTrappedChestBlock> TRAPPED_GLOWSHROOM_CHEST = HELPER.createTrappedChestBlock("glow_shroom_trapped_chest", "glow_shroom", EMProperties.GLOWSHROOM.chest(),
            EMBlockEntities.TRAPPED_GLOWSHROOM_CHEST, (type, pos, state) -> new com.teamaurora.enhanced_mushrooms.common.blockentity.EMTrappedChestBlockEntity(type, pos, state));
    public static final RegistryObject<Block> GLOWSHROOM_POST = HELPER.createFuelBlock("glow_shroom_post", ()->new WoodPostBlock(null, GLOWSHROOM_FENCE.get(), "", SoundType.WOOD), 300);
    public static final RegistryObject<Block> STRIPPED_GLOWSHROOM_POST = HELPER.createFuelBlock("stripped_glow_shroom_post", ()->new WoodPostBlock(null, GLOWSHROOM_FENCE.get(), "stripped_", SoundType.WOOD), 300);
    public static RegistryObject<Block> GLOWSHROOM_BEEHIVE;

    public static void registerCompat() {
        if (EMUtil.compatLoaded(CompatMods.BUZZIER_BEES)) {
            MUSHROOM_BEEHIVE = HELPER.createBlock("mushroom_beehive", () -> new EMBeehiveBlock((pos, state) -> EMBlockEntities.MUSHROOM_BEEHIVE.get().create(pos, state), () -> EMBlockEntities.MUSHROOM_BEEHIVE.get(), EMProperties.MUSHROOM.beehive()));
            BROWN_MUSHROOM_BEEHIVE = HELPER.createBlock("brown_mushroom_beehive", () -> new EMBeehiveBlock((pos, state) -> EMBlockEntities.BROWN_MUSHROOM_BEEHIVE.get().create(pos, state), () -> EMBlockEntities.BROWN_MUSHROOM_BEEHIVE.get(), EMProperties.BROWN.beehive()));
            GLOWSHROOM_BEEHIVE = HELPER.createBlock("glow_shroom_beehive", () -> new EMBeehiveBlock((pos, state) -> EMBlockEntities.GLOWSHROOM_BEEHIVE.get().create(pos, state), () -> EMBlockEntities.GLOWSHROOM_BEEHIVE.get(), EMProperties.GLOWSHROOM.beehive()));
        }
    }

    public static class EMProperties {
        public static final BlockSetType MUSHROOM_BLOCK_SET = BlockSetType.register(new BlockSetType(EnhancedMushrooms.MOD_ID + ":mushroom"));
        public static final WoodType MUSHROOM_WOOD_TYPE = WoodType.register(new WoodType(EnhancedMushrooms.MOD_ID + ":mushroom", MUSHROOM_BLOCK_SET));
        public static final EMWoodProperties MUSHROOM = EMWoodProperties.of(MapColor.TERRACOTTA_WHITE);
        public static final BlockSetType BROWN_BLOCK_SET = BlockSetType.register(new BlockSetType(EnhancedMushrooms.MOD_ID + ":brown_mushroom"));
        public static final WoodType BROWN_WOOD_TYPE = WoodType.register(new WoodType(EnhancedMushrooms.MOD_ID + ":brown_mushroom", BROWN_BLOCK_SET));
        public static final EMWoodProperties BROWN = EMWoodProperties.of(MapColor.COLOR_BROWN);
        public static final BlockSetType GLOWSHROOM_BLOCK_SET = BlockSetType.register(new BlockSetType(EnhancedMushrooms.MOD_ID + ":glow_shroom"));
        public static final WoodType GLOWSHROOM_WOOD_TYPE = WoodType.register(new WoodType(EnhancedMushrooms.MOD_ID + ":glow_shroom", GLOWSHROOM_BLOCK_SET));
        public static final EMWoodProperties GLOWSHROOM = EMWoodProperties.of(MapColor.COLOR_CYAN);
    }
}
