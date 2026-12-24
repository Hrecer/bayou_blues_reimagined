package com.teamaurora.enhanced_mushrooms.integration.farmers_delight;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public final class EMFDCompat {
    public static final Supplier<Block> CABINET_SUPPLIER = () -> new CabinetBlock(BlockBehaviour.Properties.copy(Blocks.BARREL));

    public static Supplier<BooleanProperty> cabinetOpenSupplier = () -> CabinetBlock.OPEN;
    public static Supplier<TagKey<Item>> cabinetTagSupplier = () -> ModTags.Items.CABINETS_WOODEN;

    @SuppressWarnings("unchecked")
    public static void registerCabinetBlockEntity() {
        // Farmers Delight only adds its own blocks to the cabinet BlockEntityType; register ours so BE type validation passes
        try {
            Field validBlocks;
            try {
                validBlocks = BlockEntityType.class.getDeclaredField("validBlocks");
            } catch (NoSuchFieldException e) {
                validBlocks = ObfuscationReflectionHelper.findField(BlockEntityType.class, "validBlocks");
            }
            validBlocks.setAccessible(true);
            BlockEntityType<?> cabinetType = ModBlockEntityTypes.CABINET.get();
            Set<Block> blocks = new HashSet<>((Set<Block>) validBlocks.get(cabinetType));
            blocks.add(EMBlocks.MUSHROOM_CABINET.get());
            blocks.add(EMBlocks.BROWN_MUSHROOM_CABINET.get());
            validBlocks.set(cabinetType, blocks);
        } catch (Exception e) {
            EnhancedMushrooms.LOGGER.error("Failed to register mushroom cabinet as a valid Farmers Delight cabinet block", e);
        }
    }
}
