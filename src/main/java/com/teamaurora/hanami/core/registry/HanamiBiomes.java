package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * 群系资源键。群系本体是 datapack JSON（{@code data/bayou_blues/worldgen/biome/yamazakura_forest.json}）。
 */
public class HanamiBiomes {

    public static final ResourceKey<Biome> YAMAZAKURA_FOREST =
            ResourceKey.create(Registries.BIOME, Hanami.location("yamazakura_forest"));
}
