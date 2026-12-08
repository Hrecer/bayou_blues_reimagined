package com.teamaurora.hanami.common.world.gen.placement;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.Stream;

/**
 * 复刻 1.16 {@code Spread32AbovePlacement}（方案 §3.3.2-3）：
 * Y <b>绝对覆盖</b>为 {@code nextInt(pos.getY() + 32)}（不是相对偏移）。
 *
 * <p><b>1.20.1 高度扩展适配</b>：1.16 世界底 Y=0，故 {@code pos.getY() + 32} 恒为正；
 * 1.20.1 世界底 Y=-64，极端深水列的绝对 Y 可能使上界非正。此时返回空流
 * （等价于 1.16 中"该列不可放置"），避免 {@code nextInt} 抛 Bound must be positive。
 */
public class Spread32AbovePlacement extends PlacementModifier {

    public static final Spread32AbovePlacement INSTANCE = new Spread32AbovePlacement();
    public static final Codec<Spread32AbovePlacement> CODEC = Codec.unit(INSTANCE);

    private Spread32AbovePlacement() {
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int bound = pos.getY() + 32;
        if (bound <= 0) {
            return Stream.empty();
        }
        int y = random.nextInt(bound);
        return Stream.of(new BlockPos(pos.getX(), y, pos.getZ()));
    }

    @Override
    public PlacementModifierType<?> type() {
        return HanamiPlacementModifiers.SPREAD_32_ABOVE.get();
    }
}
