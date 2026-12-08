package com.teamaurora.hanami.core.terrablender;

import com.mojang.datafixers.util.Pair;
import com.teamaurora.hanami.core.Hanami;
import com.teamaurora.hanami.core.registry.HanamiBiomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ModifiedVanillaOverworldBuilder;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/**
 * 山樱森林的 TerraBlender Region（方案 §5.7）。
 *
 * <p>权重 10 只决定"世界多大面积划给本 Region"（≈ weight/(weight+10)）；山樱森林的
 * 稀有度由第二层决定——只接管 {@link Biomes#FOREST} 的<b>精选气候子集</b>，其余点还原原版。
 *
 * <p><b>⚠ 必须吐原版完整参数表</b>：TerraBlender 在 Region 内查询是"取最近气候点、无视距离"。
 * 若只塞自己的点，深海/沙漠会被最近的森林点捕获 → 群系标签对但地形是海（宿主 11.1 真实事故）。
 *
 * <p>三道筛子照宿主 {@code FlowerRegion.keepAsNemophila}：排除河谷、排除低地正区、只留近内陆及更内陆。
 */
public class HanamiRegion extends Region {

    private static final long VALLEY_W_MIN = Climate.quantizeCoord(-0.05F);
    private static final long VALLEY_W_MAX = Climate.quantizeCoord(0.05F);
    private static final long LOW_SLICE_W_MIN = Climate.quantizeCoord(0.05F);
    private static final long LOW_SLICE_W_MAX = Climate.quantizeCoord(0.26666668F);
    private static final long NEAR_INLAND_C_MIN = Climate.quantizeCoord(-0.11F);

    public HanamiRegion(int weight) {
        super(Hanami.location("yamazakura_forest"), RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        int forestTotal = 0;
        int kept = 0;

        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : new ModifiedVanillaOverworldBuilder().build()) {
            Climate.ParameterPoint point = pair.getFirst();
            ResourceKey<Biome> original = pair.getSecond();

            if (original.equals(Biomes.FOREST)) {
                forestTotal++;
                if (keepAsYamazakura(point)) {
                    mapper.accept(Pair.of(point, HanamiBiomes.YAMAZAKURA_FOREST));
                    kept++;
                    continue;
                }
            }
            mapper.accept(pair);
        }

        Hanami.LOGGER.info("yamazakura_forest: {} curated climate points kept out of {} forest points", kept, forestTotal);
    }

    private static boolean keepAsYamazakura(Climate.ParameterPoint point) {
        long wMin = point.weirdness().min();
        long wMax = point.weirdness().max();

        // 1. 排除河谷切片 [-0.05, 0.05]：河流在此雕刻，群系会泡在水里
        if (wMin >= VALLEY_W_MIN && wMax <= VALLEY_W_MAX) {
            return false;
        }
        // 2. 排除低地正区 [0.05, 0.26666668]：内陆最大连片区
        if (wMin >= LOW_SLICE_W_MIN && wMax <= LOW_SLICE_W_MAX) {
            return false;
        }
        // 3. 只保留近内陆及更内陆（排除海岸/海洋）
        return point.continentalness().min() >= NEAR_INLAND_C_MIN;
    }
}
