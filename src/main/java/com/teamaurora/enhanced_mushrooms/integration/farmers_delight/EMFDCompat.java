package com.teamaurora.enhanced_mushrooms.integration.farmers_delight;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.teamaurora.bayou_blues.core.other.BETypeUtils;
import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.function.Supplier;

public final class EMFDCompat {
    public static final Supplier<Block> CABINET_SUPPLIER = () -> new CabinetBlock(BlockBehaviour.Properties.copy(Blocks.BARREL));

    public static Supplier<BooleanProperty> cabinetOpenSupplier = () -> CabinetBlock.OPEN;
    public static Supplier<TagKey<Item>> cabinetTagSupplier = () -> ModTags.Items.CABINETS_WOODEN;

    public static void registerCabinetBlockEntity() {
        // Farmers Delight only adds its own blocks to the cabinet BlockEntityType; register ours so BE type validation passes
        try {
            BETypeUtils.addValidBlocks(ModBlockEntityTypes.CABINET.get(),
                    EMBlocks.MUSHROOM_CABINET.get(), EMBlocks.BROWN_MUSHROOM_CABINET.get());
        } catch (Exception e) {
            EnhancedMushrooms.LOGGER.error("Failed to register mushroom cabinet as a valid Farmers Delight cabinet block", e);
        }
    }
}
