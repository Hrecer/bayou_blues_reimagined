package com.teamaurora.enhanced_mushrooms.core.other;

import net.minecraft.data.BlockFamily;

import static com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks.*;

public class EMBlockFamilies {
    public static final BlockFamily MUSHROOM_PLANKS_FAMILY = new BlockFamily.Builder(MUSHROOM_PLANKS.get())
            .button(MUSHROOM_BUTTON.get())
            .fence(MUSHROOM_FENCE.get())
            .fenceGate(MUSHROOM_FENCE_GATE.get())
            .pressurePlate(MUSHROOM_PRESSURE_PLATE.get())
            .sign(MUSHROOM_SIGNS.getFirst().get(), MUSHROOM_SIGNS.getSecond().get())
            .slab(MUSHROOM_SLAB.get())
            .stairs(MUSHROOM_STAIRS.get())
            .door(MUSHROOM_DOOR.get())
            .trapdoor(MUSHROOM_TRAPDOOR.get())
            .recipeGroupPrefix("wooden")
            .recipeUnlockedBy("has_planks")
            .getFamily();

    public static final BlockFamily BROWN_MUSHROOM_PLANKS_FAMILY = new BlockFamily.Builder(BROWN_MUSHROOM_PLANKS.get())
            .button(BROWN_MUSHROOM_BUTTON.get())
            .fence(BROWN_MUSHROOM_FENCE.get())
            .fenceGate(BROWN_MUSHROOM_FENCE_GATE.get())
            .pressurePlate(BROWN_MUSHROOM_PRESSURE_PLATE.get())
            .sign(BROWN_MUSHROOM_SIGNS.getFirst().get(), BROWN_MUSHROOM_SIGNS.getSecond().get())
            .slab(BROWN_MUSHROOM_SLAB.get())
            .stairs(BROWN_MUSHROOM_STAIRS.get())
            .door(BROWN_MUSHROOM_DOOR.get())
            .trapdoor(BROWN_MUSHROOM_TRAPDOOR.get())
            .recipeGroupPrefix("wooden")
            .recipeUnlockedBy("has_planks")
            .getFamily();

    public static final BlockFamily GLOWSHROOM_PLANKS_FAMILY = new BlockFamily.Builder(GLOWSHROOM_PLANKS.get())
            .button(GLOWSHROOM_BUTTON.get())
            .fence(GLOWSHROOM_FENCE.get())
            .fenceGate(GLOWSHROOM_FENCE_GATE.get())
            .pressurePlate(GLOWSHROOM_PRESSURE_PLATE.get())
            .sign(GLOWSHROOM_SIGNS.getFirst().get(), GLOWSHROOM_SIGNS.getSecond().get())
            .slab(GLOWSHROOM_SLAB.get())
            .stairs(GLOWSHROOM_STAIRS.get())
            .door(GLOWSHROOM_DOOR.get())
            .trapdoor(GLOWSHROOM_TRAPDOOR.get())
            .recipeGroupPrefix("wooden")
            .recipeUnlockedBy("has_planks")
            .getFamily();
}
