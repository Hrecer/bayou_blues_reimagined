package com.teamaurora.bayou_blues.common.world.gen.treedecorator;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;

/**
 * 通贝里藤 · 树干装饰器：每根原木的四个水平方向各 2/3 概率挂藤。
 *
 * <p>从 1.18 的 {@code TrunkThunbergiaVineDecorator}（提交 {@code d51e919} 被删）恢复，
 * 改为 1.20.1 的 {@link TreeDecorator.Context} API。
 * <p>上游 bug 已修：原来是 {@code new Random()}（每根原木每方向重建 JDK Random，
 * 同 tick 内种子可能相同导致挂藤模式重复），改为 {@code context.random()}。
 * <p>与上游一致：**挂的藤 50% 是通贝里藤、50% 是原版藤**。
 */
public class TrunkThunbergiaVineDecorator extends TreeDecorator {
    public static final TrunkThunbergiaVineDecorator INSTANCE = new TrunkThunbergiaVineDecorator();
    public static final Codec<TrunkThunbergiaVineDecorator> CODEC = Codec.unit(() -> INSTANCE);

    @Override
    protected TreeDecoratorType<?> type() {
        return FlowerFeatures.TRUNK_THUNBERGIA_VINE.get();
    }

    @Override
    public void place(Context context) {
        BlockState thunbergia = FlowerBlocks.get("thunbergia_vine").get().defaultBlockState();
        BlockState vanillaVine = Blocks.VINE.defaultBlockState();

        for (BlockPos logPos : List.copyOf(context.logs())) {
            tryPlace(context, thunbergia, vanillaVine, logPos, Direction.WEST, VineBlock.EAST);
            tryPlace(context, thunbergia, vanillaVine, logPos, Direction.EAST, VineBlock.WEST);
            tryPlace(context, thunbergia, vanillaVine, logPos, Direction.NORTH, VineBlock.SOUTH);
            tryPlace(context, thunbergia, vanillaVine, logPos, Direction.SOUTH, VineBlock.NORTH);
        }
    }

    private static void tryPlace(Context context, BlockState thunbergia, BlockState vanillaVine,
                                 BlockPos logPos, Direction side, BooleanProperty sideProperty) {
        if (context.random().nextInt(3) == 0) {
            return; // 上游是 nextInt(3) > 0，即跳过 1/3
        }
        BlockPos pos = logPos.relative(side);
        if (!context.isAir(pos)) {
            return;
        }
        BlockState state = context.random().nextBoolean() ? thunbergia : vanillaVine;
        context.setBlock(pos, state.setValue(sideProperty, true));
    }
}