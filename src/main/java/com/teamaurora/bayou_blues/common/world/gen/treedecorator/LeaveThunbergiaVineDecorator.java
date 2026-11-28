package com.teamaurora.bayou_blues.common.world.gen.treedecorator;

import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/**
 * 通贝里藤 · 树叶装饰器：每片树叶的四个水平方向各 1/4 概率挂通贝里藤，向下延伸最多 4 格。
 *
 * <p>从 1.18 的 {@code LeaveThunbergiaVineDecorator}（提交 {@code d51e919} 被删）恢复，
 * 改为 1.20.1 的 {@link TreeDecorator.Context} API。
 * <p>上游 bug 已修：删掉了未使用的局部 {@code new Random()}。
 * <p>与上游一致：树叶装饰器挂的藤 **100% 是通贝里藤**（树干装饰器才是 50/50）。
 */
public class LeaveThunbergiaVineDecorator extends TreeDecorator {
    public static final LeaveThunbergiaVineDecorator INSTANCE = new LeaveThunbergiaVineDecorator();
    public static final Codec<LeaveThunbergiaVineDecorator> CODEC = Codec.unit(() -> INSTANCE);

    @Override
    protected TreeDecoratorType<?> type() {
        return FlowerFeatures.LEAVE_THUNBERGIA_VINE.get();
    }

    @Override
    public void place(Context context) {
        for (BlockPos leafPos : context.leaves()) {
            tryPlace(context, leafPos, Direction.WEST, VineBlock.EAST);
            tryPlace(context, leafPos, Direction.EAST, VineBlock.WEST);
            tryPlace(context, leafPos, Direction.NORTH, VineBlock.SOUTH);
            tryPlace(context, leafPos, Direction.SOUTH, VineBlock.NORTH);
        }
    }

    private static void tryPlace(Context context, BlockPos leafPos, Direction side, BooleanProperty sideProperty) {
        if (context.random().nextInt(4) != 0) {
            return;
        }
        BlockPos pos = leafPos.relative(side);
        if (!context.isAir(pos)) {
            return;
        }
        // 首格朝树叶方向贴附，之后向下最多 4 格（与 1.18 一致：全程都是通贝里藤）
        // 注意：不能用 context.placeVine()，它固定放原版藤；1.18 首格也放通贝里藤。
        BlockState vine = FlowerBlocks.get("thunbergia_vine").get().defaultBlockState();
        context.setBlock(pos, vine.setValue(sideProperty, true));
        for (int i = 0; i < 4; i++) {
            pos = pos.below();
            if (!context.isAir(pos)) {
                break;
            }
            context.setBlock(pos, vine.setValue(sideProperty, true));
        }
    }
}