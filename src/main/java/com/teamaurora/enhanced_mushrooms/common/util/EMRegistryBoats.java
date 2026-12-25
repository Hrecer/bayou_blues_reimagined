package com.teamaurora.enhanced_mushrooms.common.util;

import com.teamaurora.enhanced_mushrooms.common.entity.EMBoatEntity;
import com.teamaurora.enhanced_mushrooms.common.entity.EMChestBoatEntity;
import com.teamaurora.enhanced_mushrooms.common.item.EMBoatItem;
import com.teamaurora.enhanced_mushrooms.core.other.EMBoatDispenseBehavior;
import com.teamaurora.enhanced_mushrooms.core.registry.EMEntities;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import com.teamaurora.enhanced_mushrooms.core.registry.EMItems;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.level.block.DispenserBlock;

public final class EMRegistryBoats {
    private EMRegistryBoats() {}

    public static void registerDispenserBehaviors() {
        DispenserBlock.registerBehavior(EMItems.MUSHROOM_BOAT.getFirst().get(),
                new EMBoatDispenseBehavior<>(() -> EMEntities.MUSHROOM_BOAT.get(),
                        (type, level, x, y, z) -> new EMBoatEntity(type, level, x, y, z, () -> EMItems.MUSHROOM_BOAT.getFirst().get(), () -> EMBlocks.MUSHROOM_PLANKS.get().asItem())));
        DispenserBlock.registerBehavior(EMItems.MUSHROOM_BOAT.getSecond().get(),
                new EMBoatDispenseBehavior<>(() -> EMEntities.MUSHROOM_CHEST_BOAT.get(),
                        (type, level, x, y, z) -> new EMChestBoatEntity(type, level, x, y, z, () -> EMItems.MUSHROOM_BOAT.getSecond().get(), () -> EMBlocks.MUSHROOM_PLANKS.get().asItem())));
        DispenserBlock.registerBehavior(EMItems.BROWN_MUSHROOM_BOAT.get(),
                new EMBoatDispenseBehavior<>(() -> EMEntities.BROWN_MUSHROOM_BOAT.get(),
                        (type, level, x, y, z) -> new EMBoatEntity(type, level, x, y, z, () -> EMItems.BROWN_MUSHROOM_BOAT.get(), () -> EMBlocks.BROWN_MUSHROOM_PLANKS.get().asItem())));
        DispenserBlock.registerBehavior(EMItems.GLOWSHROOM_BOAT.get(),
                new EMBoatDispenseBehavior<>(() -> EMEntities.GLOWSHROOM_BOAT.get(),
                        (type, level, x, y, z) -> new EMBoatEntity(type, level, x, y, z, () -> EMItems.GLOWSHROOM_BOAT.get(), () -> EMBlocks.GLOWSHROOM_PLANKS.get().asItem())));
    }
}
