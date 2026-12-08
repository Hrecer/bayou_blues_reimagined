package com.teamaurora.hanami.core.terrablender;

import com.mojang.datafixers.util.Pair;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/**
 * 骨架（H1）：山樱森林的 TerraBlender Region。{@code addBiomes} 暂为空，仅打日志。
 *
 * <p>TerraBlender 在构建 {@code InitialLayer} 时会先探测每个 Region 的 {@code addBiomes}
 * 是否真的吐出气候点，空实现会被自动剔除出权重表——因此 H1 注册空 Region <b>不会稀释
 * bayou 份额、不影响世界生成</b>。H6 填充三道筛子（排除河谷、排除低地正区、只留近内陆）。
 */
public class HanamiRegion extends Region {

    public HanamiRegion(int weight) {
        super(Hanami.location("yamazakura_forest"), RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        Hanami.LOGGER.info("yamazakura_forest: skeleton region (H1, addBiomes empty)");
    }
}
