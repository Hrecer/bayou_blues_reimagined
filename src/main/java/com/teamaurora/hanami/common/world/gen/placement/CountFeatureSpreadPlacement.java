package com.teamaurora.hanami.common.world.gen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * 复刻 1.16 {@code .count(FeatureSpread)}（方案 §3.3.2-4）：用于花丛的第二个 count。
 * {@code n = spread == 0 ? base : base + nextInt(spread + 1)}；n<=0 时输出为空。
 * 花丛用 {@code base=-3, spread=4} → sample ∈ [-3,1]。
 */
public class CountFeatureSpreadPlacement extends PlacementModifier {

    public static final Codec<CountFeatureSpreadPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("base").forGetter(p -> p.base),
            Codec.INT.fieldOf("spread").forGetter(p -> p.spread)
    ).apply(instance, CountFeatureSpreadPlacement::new));

    private final int base;
    private final int spread;

    public CountFeatureSpreadPlacement(int base, int spread) {
        this.base = base;
        this.spread = spread;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int n = spread == 0 ? base : base + random.nextInt(spread + 1);
        return IntStream.range(0, n).mapToObj(i -> pos);
    }

    @Override
    public PlacementModifierType<?> type() {
        return HanamiPlacementModifiers.COUNT_FEATURE_SPREAD.get();
    }
}
