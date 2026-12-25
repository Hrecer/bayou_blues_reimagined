package com.teamaurora.bayou_blues.core.terrablender;

import com.mojang.datafixers.util.Pair;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.registry.FlowerBiomes;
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
 * Abundance 的 TerraBlender 区域。
 *
 * <p>三个花田群系共享一个 Region（权重见 {@code BayouBluesConfig.abundanceWeight}，默认 2 → 约占世界 16.7%）：
 * <ul>
 *   <li>{@code lavender_fields} ← 替换 plains 的<b>精选子集</b>（见下）</li>
 *   <li>{@code lavender_forest} ← 替换 forest 的<b>精选子集</b>（见下）</li>
 *   <li>{@code nemophila_fields} ← 替换 sunflower_plains 的<b>精选子集</b>（见下）</li>
 * </ul>
 *
 * <p><b>⚠ 为什么三个群系都从「整群系替换」改为「逐点精选」</b>：整群系替换等于 100% 占用
 * 原版槽位，而 plains/forest 都是大面积常见群系，实测观感过于频繁。逐点精选只接管一部分
 * 气候点，其余点还原成原版群系——这样不动 Region 权重（权重是三个群系共用的，改它会连带
 * nemophila），也能单独降低薰衣草两个群系的存在感。</p>
 *
 * <p><b>⚠ 为什么必须吐「原版全表」而不是只 addBiomeSimilar</b>：TerraBlender 在 Region 内查询是
 * 「取最近气候点、无视距离」（{@code MixinParameterList.findValuePositional}）。如果只往 Region 里
 * 塞 plains/forest 的点，Region 的 R 树里没有 ocean/desert 等其他气候点，深海/沙漠坐标就会被最近的
 * 「花田点」捕获 → 深海贴上花田标签、整片大海变成花田（实机 F3 已证实：
 * {@code Biome: abundance:lavender_fields} 却 {@code Biome builder: Deep ocean}）。
 * 正确做法：用 {@link ModifiedVanillaOverworldBuilder} 吐<b>原版完整参数表</b>再替换目标群系，
 * 这样 ocean/desert 等点都在，深海正确归属海洋（同主模组 BayouBluesRegion 的做法）。
 *
 * <p><b>⚠ nemophila 为什么只接管 sunflower_plains 的「精选子集」而非全部点</b>：
 * 实机日志证实 sunflower_plains 在原版有 76 个参数点。整表接管会同时吞下两个病态切片：
 * <ol>
 *   <li><b>落在河谷</b>：河谷切片（weirdness ∈ [-0.05, 0.05]）正是河流雕刻的位置。替换后河床被贴上
 *       nemophila 标签却全是水，长不出任何花（旧存档实机现象：一小片群系整个泡在河里、无喜林草）。</li>
 *   <li><b>面积过大</b>：低地切片（weirdness ∈ [0.05, 0.2667]）在「内陆低侵蚀平原」上形成巨大连片。
 *       实机 F3 证实 {@code Biome builder PV: Low C: Mid inland E: 2 T: 2 H: 0} + {@code W: 0.125}
 *       （0.125 正落低地切片）——一整片低地全是 nemophila。</li>
 * </ol>
 * 因此改为<b>精选子集</b>：排除河谷、排除低地切片中的 E2~E6 平坦低地、排除海岸/近岸（只留近内陆及更内陆），
 * 让 nemophila 只落在「内陆、非河谷、非平坦低地」的地块上。保留的点数在运行时日志中打印
 * （{@code nemophila_fields: N curated climate points ...}），仍远多于 /locate 可达下限
 * （对比：只留 1 点会稀有到不可达）。BayouBluesRegion 也用同一个 {@link #keepAsNemophila} 判定
 * 接管原版 sunflower_plains 槽位，提高出现频次并缩短 /locate 平均距离。</p>
 */
public class FlowerRegion extends Region {

    // 原版 OverworldBiomeBuilder 的切片边界（用 Climate.quantizeCoord 保证与原版量化一致）
    /** 河谷 weirdness 切片 [-0.05, 0.05]：河流雕刻处，必须排除。 */
    private static final long VALLEY_W_MIN = Climate.quantizeCoord(-0.05F);
    private static final long VALLEY_W_MAX = Climate.quantizeCoord(0.05F);
    /** 低地负区 weirdness 切片 [-0.26666668, -0.05]：低洼盆地，薰衣草两群系排除（方案 A）。 */
    private static final long LOW_NEG_W_MIN = Climate.quantizeCoord(-0.26666668F);
    /** 低地正区 weirdness 切片 [0.05, 0.26666668]：内陆连片区，高侵蚀部分排除。 */
    private static final long LOW_SLICE_W_MIN = Climate.quantizeCoord(0.05F);
    private static final long LOW_SLICE_W_MAX = Climate.quantizeCoord(0.26666668F);
    /** 低地切片内仅放行 E0~E1（erosion <= -0.375，有起伏的边缘地形），排除 E2~E6 平坦低地。 */
    private static final long LOW_SLICE_HILLY_E_MAX = Climate.quantizeCoord(-0.375F);
    /** 近内陆 continentalness 起点 -0.11：低于此值即海岸/海洋，排除以避免低洼水域。 */
    private static final long NEAR_INLAND_C_MIN = Climate.quantizeCoord(-0.11F);

    public FlowerRegion(int weight) {
        super(FlowerBiomes.REGION_LOCATION, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        ModifiedVanillaOverworldBuilder builder = new ModifiedVanillaOverworldBuilder();
        // 注意：不整群系 replaceBiome(PLAINS/FOREST/SUNFLOWER_PLAINS)，三个群系都逐点筛选后替换。

        int plainsTotal = 0;
        int lavenderFieldsPoints = 0;
        int forestTotal = 0;
        int lavenderForestPoints = 0;
        int sunflowerTotal = 0;
        int nemophilaPoints = 0;

        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : builder.build()) {
            Climate.ParameterPoint point = pair.getFirst();
            ResourceKey<Biome> original = pair.getSecond();

            if (original.equals(Biomes.PLAINS)) {
                plainsTotal++;
                if (keepAsLavender(point)) {
                    mapper.accept(Pair.of(point, FlowerBiomes.LAVENDER_FIELDS));
                    lavenderFieldsPoints++;
                    continue;
                }
            } else if (original.equals(Biomes.FOREST)) {
                forestTotal++;
                if (keepAsLavender(point)) {
                    mapper.accept(Pair.of(point, FlowerBiomes.LAVENDER_FOREST));
                    lavenderForestPoints++;
                    continue;
                }
            } else if (original.equals(Biomes.SUNFLOWER_PLAINS)) {
                sunflowerTotal++;
                if (keepAsNemophila(point)) {
                    mapper.accept(Pair.of(point, FlowerBiomes.NEMOPHILA_FIELDS));
                    nemophilaPoints++;
                    continue;
                }
            }
            // 未接管的点原样保留为原版群系。
            mapper.accept(pair);
        }
        BayouBlues.LOGGER.info("lavender_fields: {} curated climate points kept out of {} plains points",
                lavenderFieldsPoints, plainsTotal);
        BayouBlues.LOGGER.info("lavender_forest: {} curated climate points kept out of {} forest points",
                lavenderForestPoints, forestTotal);
        BayouBlues.LOGGER.info("nemophila_fields: {} curated climate points kept out of {} sunflower points",
                nemophilaPoints, sunflowerTotal);
    }

    /**
     * 薰衣草两群系（plains / forest）的逐点筛选 —— 方案 A。
     *
     * <p>排除河谷切片（河流雕刻处，群系会泡在水里长不出花）+ 低地负区（低洼盆地，最容易被撞见），
     * 约让出 16% 的薰衣草气候空间，其余点还原成原版 plains / forest。
     * 低地正区不排除：那是 nemophila 的排除项，对 plains/forest 保留可维持两群系分布自然。
     */
    private static boolean keepAsLavender(Climate.ParameterPoint point) {
        long wMin = point.weirdness().min();
        long wMax = point.weirdness().max();

        // 河谷切片 [-0.05, 0.05]
        if (wMin >= VALLEY_W_MIN && wMax <= VALLEY_W_MAX) {
            return false;
        }
        // 低地负区 [-0.26666668, -0.05]
        return !(wMin >= LOW_NEG_W_MIN && wMax <= VALLEY_W_MIN);
    }

    /**
     * 判断某个 sunflower_plains 气候点是否应改造成 nemophila_fields。
     * 排除：河谷切片（河流）、低地切片中的 E2~E6 平坦低地、海岸/海洋（低洼水域）。
     */
    public static boolean keepAsNemophila(Climate.ParameterPoint point) {
        long wMin = point.weirdness().min();
        long wMax = point.weirdness().max();

        // 1. 排除河谷切片 [-0.05, 0.05]：河流在此雕刻，否则群系落在河里长不出花
        if (wMin >= VALLEY_W_MIN && wMax <= VALLEY_W_MAX) {
            return false;
        }
        // 2. 低地切片 [0.05, 0.26666668]：仅排除 E2~E6 平坦低地，放行 E0~E1 使单块面积增至约 1.5 倍
        if (wMin >= LOW_SLICE_W_MIN && wMax <= LOW_SLICE_W_MAX
                && point.erosion().max() > LOW_SLICE_HILLY_E_MAX) {
            return false;
        }
        // 3. 只保留近内陆及更内陆（排除海岸/海洋），避免低洼水域
        return point.continentalness().min() >= NEAR_INLAND_C_MIN;
    }
}
