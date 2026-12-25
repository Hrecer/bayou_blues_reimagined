package com.teamaurora.bayou_blues.core.other;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class BETypeUtils {

    private BETypeUtils() {}

    public static void addValidBlocks(BlockEntityType<?> type, Block... blocks) {
        Set<Block> merged = new HashSet<>(type.validBlocks);
        Collections.addAll(merged, blocks);
        type.validBlocks = merged;
    }
}
