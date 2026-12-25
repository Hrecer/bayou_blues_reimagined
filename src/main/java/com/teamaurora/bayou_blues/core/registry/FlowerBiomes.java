package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

/**
 * 群系资源键。群系本体是 datapack JSON（{@code data/bayou_blues/worldgen/biome/*.json}）。
 */
public class FlowerBiomes {

    public static final ResourceLocation REGION_LOCATION = BayouBlues.location("overworld_abundance");

    public static final ResourceKey<Biome> LAVENDER_FIELDS =
            ResourceKey.create(Registries.BIOME, BayouBlues.location("lavender_fields"));
    public static final ResourceKey<Biome> LAVENDER_FOREST =
            ResourceKey.create(Registries.BIOME, BayouBlues.location("lavender_forest"));
    public static final ResourceKey<Biome> NEMOPHILA_FIELDS =
            ResourceKey.create(Registries.BIOME, BayouBlues.location("nemophila_fields"));
}
