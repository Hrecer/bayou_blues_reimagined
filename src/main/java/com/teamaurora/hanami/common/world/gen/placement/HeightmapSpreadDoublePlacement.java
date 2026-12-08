package com.teamaurora.hanami.common.world.gen.placement;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.Stream;

/**
 * 复刻 1.16 {@code HeightmapSpreadDoublePlacement}（方案 §3.3.2-1）：
 * {@code h = 地表绝对 Y}；空列返回空；Y = {@code nextInt(h * 2)}，无 +1。
 * XZ 的随机由前面的 {@code in_square} 提供。
 *
 * <p><b>1.20.1 高度扩展适配</b>：1.16 与 1.20.1 的 {@code getHeight} 对非空列都返回<b>地表绝对 Y</b>
 * （地表在 Y=70 时两版都返回 70），差别只在空列哨兵值：1.16 为 0，1.20.1 为世界底（-64）。
 * 故 1.16 的 {@code nextInt(h * 2)} 直接沿用绝对 Y 即逐位等价，只需把"空列"判定从
 * {@code h == 0} 换成"返回值为非正"。这样既不会对负上界抛
 * {@code IllegalArgumentException: Bound must be positive}，也保住 1.16 的散布密度
 * （若误用"距世界底高度"则上界翻倍，生成密度会减半）。
 */
public class HeightmapSpreadDoublePlacement extends PlacementModifier {

    public static final HeightmapSpreadDoublePlacement INSTANCE = new HeightmapSpreadDoublePlacement();
    public static final Codec<HeightmapSpreadDoublePlacement> CODEC = Codec.unit(INSTANCE);

    private HeightmapSpreadDoublePlacement() {
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int x = pos.getX();
        int z = pos.getZ();
        int surfaceY = context.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (surfaceY <= 0) {
            return Stream.empty();
        }
        return Stream.of(new BlockPos(x, random.nextInt(surfaceY * 2), z));
    }

    @Override
    public PlacementModifierType<?> type() {
        return HanamiPlacementModifiers.HEIGHTMAP_SPREAD_DOUBLE.get();
    }
}
