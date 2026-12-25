package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/**
 * 山樱木种。告示牌贴图/模型层由 Forge patch 按 WoodType 命名空间解析，
 * 因此 name 用 {@code bayou_blues:yamazakura}（经 {@link Hanami#MOD_ID} 自动跟随）。
 */
public class HanamiWoodTypes {
    public static final BlockSetType YAMAZAKURA_BLOCK_SET =
            BlockSetType.register(new BlockSetType(Hanami.MOD_ID + ":yamazakura"));
    public static final WoodType YAMAZAKURA =
            WoodType.register(new WoodType(Hanami.MOD_ID + ":yamazakura", YAMAZAKURA_BLOCK_SET));
}
