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
 * 山樱森林的 TerraBlender Region（方案 §5.7 / D16）。
 *
 * <p><b>核心难点：为什么山樱老是"窄条碎片"</b>。用真实存档量化过（4304 区块）：
 * 同一世界里<b>原版森林</b>长成 12×18、9×14 的大块，而<b>山樱</b>曾碎成 9×8、6×4、5×7、3×2。
 * 两者气候点其实完全相同（只换了群系 ID），所以"碎"的根因有两层：
 * <ol>
 *   <li><b>气候形状本身又长又薄</b>：原版森林在气候空间是「温度很宽(≈1.0) × 湿度很窄(仅
 *       {@code [-0.1,0.1]}，约 0.2)」。湿度是<b>窄维</b>，它的等值线在世界里就是一条沿噪声
 *       等高线走的<b>细带</b>——这是"窄条"的几何来源。</li>
 *   <li><b>地盘边界纵切</b>：TerraBlender 按 uniqueness 噪声把世界切成大格子分给各 Region，
 *       山樱只占约 31% 地盘。一片连续森林跨过地盘边界时，落在山樱格子的半边变山樱、另一半
 *       仍是原版森林，于是出现虚线。这层无法靠气候盒子消除，是 TerraBlender 多 Region 机制的固有代价。</li>
 * </ol>
 *
 * <p><b>D16 修订 A：补宽窄维 + 收窄温度 → 成块</b>。既然窄在湿度维，就把湿度维<b>补宽</b>：除
 * {@link Biomes#FOREST} 外，把同为温带阔叶林的 {@link Biomes#BIRCH_FOREST} 也一起接管（森林占湿度
 * {@code [-0.1,0.1]}、桦木林占相邻的 {@code [0.1,0.3]}）。两者都变山樱后，湿度覆盖 {@code [-0.1,0.3]}
 * （宽 0.2→0.4，<b>窄维翻倍</b>），细带变粗带；同时把温度收窄到寒温带+温带 {@code [-0.45,0.2]}，
 * 长宽比从 2.5 降到约 1.6。实测新世界主簇由 9×8 变成 21×20（近似正方形）大块。
 *
 * <p><b>D16 修订 B（本次）：长在山上、避开河边、再缩面积</b>。实测成块后，用户反馈希望山樱
 * <b>更多长在山地</b>而非河畔，并进一步缩小面积。对应原版气候的两维：
 * <ul>
 *   <li><b>侵蚀(erosion)越低=地形越高</b>：原版 {@code addPeaks} 用 {@code erosions[0]} 选尖峰群系
 *       （JAGGED_PEAKS 等），可见 {@code erosion∈[-1,-0.2225]}（即 erosions 0-2）就是山峰/高坡/山腰。
 *       本版只接管 {@code erosion.max <= -0.2225}，<b>排除平坦低地（erosions 3-6）</b> → 只长在山上。</li>
 *   <li><b>怪异度(weirdness)在 {@code [-0.05,0.05]} = 河流雕刻带</b>：原版河谷切片 {@code addValleys}
 *       正是此处，river 群系与河水都在这一带生成。本版<b>排除该河谷切片</b> → 不长在河畔/不被河切开。</li>
 * </ul>
 * 只排除<b>窄河谷</b>一条、不切低地正/负区等大段（旧版切多段正是"平行窄条"的根因，勿重蹈）。侵蚀过滤
 * 只去掉低地整段（沿侵蚀维连续），不会让湿度窄维变窄，故不重新引入细条。面积由 1.38% 降到约 0.56%。
 *
 * <p><b>⚠ 必须吐原版完整参数表</b>：TerraBlender 在 Region 内查询是"取最近气候点、无视距离"
 * （{@code MixinParameterList.findValuePositional}）。未命中的点一律原样吐回
 * （{@code mapper.accept(pair)}），否则深海/沙漠会被最近的森林点捕获 → 群系标签对但地形是海
 * （宿主 11.1 真实事故）。
 */
public class HanamiRegion extends Region {

    /** 温度下限 -0.45：低于此值进入冻原（{@code [-1,-0.45]}），排除（太冷，不适合山樱）。 */
    private static final long TEMPERATE_T_MIN = Climate.quantizeCoord(-0.45F);
    /** 温度上限 0.2：高于此值进入暖带/热带（{@code [0.2,0.55]} 起），排除（太热，且靠它压回面积）。 */
    private static final long TEMPERATE_T_MAX = Climate.quantizeCoord(0.2F);
    /** 近内陆 continentalness 起点 -0.11：低于此值即海岸/海洋，排除（避免泡水）。 */
    private static final long NEAR_INLAND_C_MIN = Climate.quantizeCoord(-0.11F);
    /**
     * 侵蚀上限 -0.2225：erosion ≤ 此值即 erosions 0-2（尖峰/高坡/山腰）。
     * 原版 {@code addPeaks} 用 erosions[0] 选尖峰群系，故低侵蚀 = 高山。排除 erosions 3-6（平坦低地）。
     */
    private static final long MOUNTAIN_E_MAX = Climate.quantizeCoord(-0.2225F);
    /** 河谷怪异度切片 [-0.05, 0.05]：河流雕刻处，排除（避免长在河畔/被河切开）。 */
    private static final long VALLEY_W_MIN = Climate.quantizeCoord(-0.05F);
    private static final long VALLEY_W_MAX = Climate.quantizeCoord(0.05F);

    public HanamiRegion(int weight) {
        super(Hanami.location("yamazakura_forest"), RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        int familyTotal = 0;
        int kept = 0;

        for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : new ModifiedVanillaOverworldBuilder().build()) {
            Climate.ParameterPoint point = pair.getFirst();
            ResourceKey<Biome> original = pair.getSecond();

            // 温带阔叶林家族：森林 + 桦木林。两者湿度相邻（[-0.1,0.1] 与 [0.1,0.3]），
            // 一起接管才能把山樱的窄湿度维补宽成 0.4，细带变粗带。
            if (original.equals(Biomes.FOREST) || original.equals(Biomes.BIRCH_FOREST)) {
                familyTotal++;
                boolean temperate = point.temperature().min() >= TEMPERATE_T_MIN
                        && point.temperature().max() <= TEMPERATE_T_MAX;
                boolean inland = point.continentalness().min() >= NEAR_INLAND_C_MIN;
                boolean mountainous = point.erosion().max() <= MOUNTAIN_E_MAX;
                boolean notValley = !(point.weirdness().min() >= VALLEY_W_MIN
                        && point.weirdness().max() <= VALLEY_W_MAX);
                if (temperate && inland && mountainous && notValley) {
                    mapper.accept(Pair.of(point, HanamiBiomes.YAMAZAKURA_FOREST));
                    kept++;
                    continue;
                }
            }
            // 未命中的点原样吐回（必须，防"最近点捕获"事故）
            mapper.accept(pair);
        }

        Hanami.LOGGER.info("yamazakura_forest: {} points kept (of {}; forest+birch, temperate T[-0.45,0.2], inland, MOUNTAIN erosion<=-0.2225, no river-valley)",
                kept, familyTotal);
    }
}
