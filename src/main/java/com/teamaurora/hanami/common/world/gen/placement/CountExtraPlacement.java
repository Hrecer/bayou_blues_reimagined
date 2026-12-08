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
 * 复刻 1.16 {@code CountExtraPlacement}（方案 §3.3.2-2）：
 * {@code n = count + (nextFloat() < extraChance ? extraCount : 0)}，产出 n 个同点。
 * 必须先消耗一次 {@code nextFloat()}（随机消耗顺序逐位一致）。
 */
public class CountExtraPlacement extends PlacementModifier {

    public static final Codec<CountExtraPlacement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("count").forGetter(p -> p.count),
            Codec.FLOAT.fieldOf("extra_chance").forGetter(p -> p.extraChance),
            Codec.INT.fieldOf("extra_count").forGetter(p -> p.extraCount)
    ).apply(instance, CountExtraPlacement::new));

    private final int count;
    private final float extraChance;
    private final int extraCount;

    public CountExtraPlacement(int count, float extraChance, int extraCount) {
        this.count = count;
        this.extraChance = extraChance;
        this.extraCount = extraCount;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int n = count + (random.nextFloat() < extraChance ? extraCount : 0);
        return IntStream.range(0, n).mapToObj(i -> pos);
    }

    @Override
    public PlacementModifierType<?> type() {
        return HanamiPlacementModifiers.COUNT_EXTRA.get();
    }
}
