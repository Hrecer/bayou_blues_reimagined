package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

public class FlowerWoodTypes {
    public static final BlockSetType JACARANDA_BLOCK_SET = BlockSetType.register(new BlockSetType(BayouBlues.MOD_ID + ":jacaranda"));
    public static final WoodType JACARANDA = WoodType.register(new WoodType(BayouBlues.MOD_ID + ":jacaranda", JACARANDA_BLOCK_SET));

    public static final BlockSetType REDBUD_BLOCK_SET = BlockSetType.register(new BlockSetType(BayouBlues.MOD_ID + ":redbud"));
    public static final WoodType REDBUD = WoodType.register(new WoodType(BayouBlues.MOD_ID + ":redbud", REDBUD_BLOCK_SET));
}
