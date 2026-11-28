package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 河岸咖啡。在离水面不远的地面上，把草皮换成<b>湿润耕地</b>，再在上面种一株<b>成熟咖啡灌木</b>。
 *
 * <p><b>为什么不用 {@code minecraft:vegetation_patch}</b>：实机测试（470 个丛林区块）
 * 该特征一次都没执行，耕地和灌木双双为 0。改用自建 Feature 直接控制放置逻辑，行为完全可控。
 *
 * <p>放置规则：
 * <ol>
 *   <li>水平 2~4 格内必须有水（上下各放宽 1 格，兼容河岸比水面高一格的地形）</li>
 *   <li>脚下必须是 {@link BlockTags#DIRT}（草/泥土/砂土…）</li>
 *   <li>本格与上方必须是空气</li>
 *   <li>脚下替换成 {@code farmland[moisture=7]}，上方放 {@code coffee_shrub[age=3]}</li>
 * </ol>
 *
 * <p>生成的就是玩家能种出的那个方块，没有"野生变体"。
 */
public class CoffeeWaterfrontFeature extends Feature<NoneFeatureConfiguration> {

    /** 距水最大水平距离（格）。 */
    private static final int WATER_SEARCH = 4;
    /** 距水最大垂直偏差（格）：河岸常比水面高 1 格。 */
    private static final int WATER_Y_TOLERANCE = 1;

    public CoffeeWaterfrontFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos origin = ctx.origin();

        // 在 5×5 范围内随便挑几个位置试，找到第一个合法的
        for (int attempt = 0; attempt < 8; attempt++) {
            int dx = rand.nextInt(5) - 2;
            int dz = rand.nextInt(5) - 2;
            BlockPos pos = origin.offset(dx, 0, dz);

            // 从上往下找地表（最多 6 格，避免挖到洞里）
            BlockPos surface = null;
            for (int dy = 3; dy >= -6; dy--) {
                BlockPos p = pos.offset(0, dy, 0);
                BlockState below = level.getBlockState(p.below());
                if (below.is(BlockTags.DIRT)
                        && level.isEmptyBlock(p)
                        && level.isEmptyBlock(p.above())) {
                    surface = p;
                    break;
                }
            }
            if (surface == null) {
                continue;
            }

            if (!isNearWater(level, surface)) {
                continue;
            }

            // 铺湿润耕地
            level.setBlock(surface.below(),
                    Blocks.FARMLAND.defaultBlockState().setValue(
                            net.minecraft.world.level.block.FarmBlock.MOISTURE, 7), 2);
            // 种成熟灌木
            BlockState shrub = FlowerBlocks.COFFEE_SHRUB.get().defaultBlockState()
                    .setValue(com.teamaurora.bayou_blues.common.block.CoffeeShrubBlock.AGE, 3);
            level.setBlock(surface, shrub, 2);
            return true;
        }
        return false;
    }

    /** 水平 2~4 格、垂直 ±1 格内是否有水。 */
    private static boolean isNearWater(WorldGenLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int dist = 2; dist <= WATER_SEARCH; dist++) {
            for (int[] dir : new int[][]{{dist, 0}, {-dist, 0}, {0, dist}, {0, -dist}}) {
                for (int dy = -WATER_Y_TOLERANCE; dy <= WATER_Y_TOLERANCE; dy++) {
                    probe.set(pos.getX() + dir[0], pos.getY() + dy, pos.getZ() + dir[1]);
                    if (level.getFluidState(probe).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}