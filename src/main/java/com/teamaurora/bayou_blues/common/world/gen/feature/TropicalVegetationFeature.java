package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 热带植被：通贝里藤 1 份 + 热带草 2 份 + 热带蕨 2 份（权重 1:2:2）。
 *
 * <p><b>为什么不是纯 JSON</b>：{@link VineBlock#canSurvive} 要求至少一个面已连接，
 * 而 {@code simple_block} 只会放置方块默认状态（五面全 false）——在平坦地面上藤永远放不下去。
 * 原版丛林藤靠 {@code VinesFeature} 扫描方向并设置对应属性；这里对藤走同样逻辑，
 * 草/蕨仍用普通放置。
 */
public class TropicalVegetationFeature extends Feature<NoneFeatureConfiguration> {

    public TropicalVegetationFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource random = ctx.random();
        BlockPos origin = ctx.origin();
        BlockState grass = FlowerBlocks.get("tropical_grass").get().defaultBlockState();
        BlockState fern = FlowerBlocks.get("tropical_fern").get().defaultBlockState();
        BlockState vine = FlowerBlocks.get("thunbergia_vine").get().defaultBlockState();

        boolean placed = false;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, -3, -3), origin.offset(3, 3, 3))) {
            if (!origin.closerThan(pos, 3.0) || !level.isEmptyBlock(pos)) {
                continue;
            }
            int roll = random.nextInt(5);
            if (roll < 2) {
                if (grass.canSurvive(level, pos)) {
                    level.setBlock(pos, grass, 2);
                    placed = true;
                }
            } else if (roll < 4) {
                if (fern.canSurvive(level, pos)) {
                    level.setBlock(pos, fern, 2);
                    placed = true;
                }
            } else {
                BlockState vineAtPos = null;
                for (Direction direction : Direction.values()) {
                    if (direction == Direction.DOWN) {
                        continue;
                    }
                    if (VineBlock.isAcceptableNeighbour(level, pos.relative(direction), direction)) {
                        vineAtPos = vine.setValue(VineBlock.getPropertyForFace(direction), true);
                        break;
                    }
                }
                if (vineAtPos != null) {
                    level.setBlock(pos, vineAtPos, 2);
                    placed = true;
                }
            }
        }
        return placed;
    }
}
