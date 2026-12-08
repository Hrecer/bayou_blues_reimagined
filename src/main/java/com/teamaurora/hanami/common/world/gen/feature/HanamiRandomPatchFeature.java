package com.teamaurora.hanami.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * 复刻 1.16 {@code RandomPatchFeature} 的「每片只采样一次状态」语义（配置见 {@link PatchConfiguration}）。
 *
 * <p><b>为什么需要自研</b>：1.16 的 {@code RandomPatchFeature} 在循环<b>之前</b>调一次
 * {@code stateProvider.getState(...)}，整片花用同一种状态；1.20.1 的
 * {@code minecraft:random_patch} 内层是 {@code simple_block}，每株单独采样 → 加权提供器
 * （如郁金香 2:2:1）会混出多色斑驳。对 Hanami 而言只有郁金香花丛受影响（其余花丛都是单状态），
 * 但属玩家可见的观感差异，按方案 §4 等价标准必须复刻。
 */
public class HanamiRandomPatchFeature extends Feature<HanamiRandomPatchFeature.PatchConfiguration> {

    public record PatchConfiguration(int tries, int xzSpread, int ySpread, boolean project, BlockStateProvider toPlace)
            implements FeatureConfiguration {
        public static final Codec<PatchConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("tries").orElse(128).forGetter(PatchConfiguration::tries),
                Codec.INT.fieldOf("xz_spread").orElse(7).forGetter(PatchConfiguration::xzSpread),
                Codec.INT.fieldOf("y_spread").orElse(3).forGetter(PatchConfiguration::ySpread),
                Codec.BOOL.fieldOf("project").orElse(true).forGetter(PatchConfiguration::project),
                BlockStateProvider.CODEC.fieldOf("to_place").forGetter(PatchConfiguration::toPlace)
        ).apply(instance, PatchConfiguration::new));
    }

    public HanamiRandomPatchFeature(Codec<PatchConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<PatchConfiguration> context) {
        PatchConfiguration config = context.config();
        RandomSource rand = context.random();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        // 整片只采样这一次（1.16 语义）
        BlockState state = config.toPlace().getState(rand, origin);

        // 1.16：project=true 时先投影到 WORLD_SURFACE_WG
        BlockPos projected = config.project()
                ? level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin)
                : origin;
        int placed = 0;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        int xz = config.xzSpread() + 1;
        int y = config.ySpread() + 1;

        for (int i = 0; i < config.tries(); ++i) {
            mutable.setWithOffset(projected,
                    rand.nextInt(xz) - rand.nextInt(xz),
                    rand.nextInt(y) - rand.nextInt(y),
                    rand.nextInt(xz) - rand.nextInt(xz));
            if (level.isEmptyBlock(mutable) && state.canSurvive(level, mutable)) {
                if (state.getBlock() instanceof DoublePlantBlock) {
                    // 1.16 DoublePlantBlockPlacer 直接 placeAt，不检查上方是否为空（会连同上半块写入上方）
                    DoublePlantBlock.placeAt(level, state, mutable, 2);
                } else {
                    level.setBlock(mutable, state, 2);
                }
                placed++;
            }
        }
        return placed > 0;
    }
}
