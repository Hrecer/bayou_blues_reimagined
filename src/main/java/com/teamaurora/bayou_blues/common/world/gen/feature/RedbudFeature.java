package com.teamaurora.bayou_blues.common.world.gen.feature;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.teamaurora.bayou_blues.common.util.DirectionalBlockPos;
import com.teamaurora.bayou_blues.common.util.TreeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * 紫荆树。逐行翻译自 1.16.5 {@code RedbudFeature}。
 *
 * <p>三种树冠形态（variant 0/1/2），高度 2–4。装饰器与蓝花楹一致。
 */
public class RedbudFeature extends Feature<TreeConfiguration> {

    public RedbudFeature(Codec<TreeConfiguration> config) {
        super(config);
    }

    @Override
    public boolean place(FeaturePlaceContext<TreeConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos origin = ctx.origin();
        TreeConfiguration config = ctx.config();

        int height = rand.nextInt(3) + 2;
        if (origin.getY() <= level.getMinBuildHeight() || origin.getY() + height > level.getMaxBuildHeight() - 2) {
            return false;
        }
        if (!TreeUtil.isValidGround(level, origin.below())) {
            return false;
        }

        List<DirectionalBlockPos> logs = new ArrayList<>();
        List<BlockPos> leaves = new ArrayList<>();

        for (int i = 0; i <= height; i++) {
            logs.add(new DirectionalBlockPos(origin.above(i), Direction.UP));
        }

        int variant = rand.nextInt(3);
        if (variant == 0) {
            Direction dir = Direction.from2DDataValue(rand.nextInt(4));
            int offset1 = rand.nextInt(3) - 1;
            int offset2 = rand.nextInt(3) - 1;
            BlockPos bp1 = origin.above(height).relative(dir).relative(dir.getClockWise(), offset1);
            BlockPos bp2 = origin.above(height).relative(dir, -1).relative(dir.getClockWise(), offset2);
            logs.add(new DirectionalBlockPos(bp1, dir));
            logs.add(new DirectionalBlockPos(bp2, dir));
            addCanopy(bp1.relative(dir), leaves, rand);
            addCanopy(bp2.relative(dir, -1), leaves, rand);
        } else if (variant == 1) {
            Direction dir = Direction.from2DDataValue(rand.nextInt(4));
            BlockPos bp1 = origin.above(height).relative(dir);
            BlockPos bp2 = origin.above(height).relative(dir, -1).relative(dir.getClockWise());
            BlockPos bp3 = origin.above(height).relative(dir, -1).relative(dir.getClockWise(), -1);
            logs.add(new DirectionalBlockPos(bp1, dir));
            logs.add(new DirectionalBlockPos(bp2, dir));
            logs.add(new DirectionalBlockPos(bp3, dir));
            addCanopy(bp1.relative(dir), leaves, rand);
            addCanopy(bp2.relative(dir, -1), leaves, rand);
            addCanopy(bp3.relative(dir, -1), leaves, rand);
        } else {
            logs.add(new DirectionalBlockPos(origin.above(height).north(), Direction.NORTH));
            logs.add(new DirectionalBlockPos(origin.above(height).east(), Direction.EAST));
            logs.add(new DirectionalBlockPos(origin.above(height).south(), Direction.SOUTH));
            logs.add(new DirectionalBlockPos(origin.above(height).west(), Direction.WEST));
            addCanopy(origin.above(height).north(2), leaves, rand);
            addCanopy(origin.above(height).east(2), leaves, rand);
            addCanopy(origin.above(height).south(2), leaves, rand);
            addCanopy(origin.above(height).west(2), leaves, rand);
        }
        addCanopy(origin.above(height + 1), leaves, rand);

        List<BlockPos> leavesClean = cleanLeavesArray(leaves, logs);

        boolean flag = true;
        for (DirectionalBlockPos log : logs) {
            if (!TreeUtil.isValidTrunkPosition(level, log.pos)) {
                flag = false;
            }
        }
        if (!flag) {
            return false;
        }

        TreeUtil.setDirtAt(level, origin.below());

        for (DirectionalBlockPos log : logs) {
            TreeUtil.placeDirectionalLogAt(level, log.pos, log.direction, rand, config);
        }
        for (BlockPos leaf : leavesClean) {
            TreeUtil.placeLeafAt(level, leaf, rand, config);
        }

        Set<BlockPos> set = Sets.newHashSet();
        BiConsumer<BlockPos, BlockState> decSet = (blockPos, blockState) -> {
            set.add(blockPos.immutable());
            level.setBlock(blockPos, blockState, 19);
        };

        List<BlockPos> logsPos = new ArrayList<>();
        for (DirectionalBlockPos log : logs) {
            logsPos.add(log.pos);
        }

        if (!config.decorators.isEmpty()) {
            logsPos.sort(Comparator.comparingInt(Vec3i::getY));
            leavesClean.sort(Comparator.comparingInt(Vec3i::getY));
            TreeDecorator.Context decoratorContext =
                    new TreeDecorator.Context(level, decSet, rand, Sets.newHashSet(logsPos), Sets.newHashSet(leavesClean), Sets.newHashSet());
            config.decorators.forEach(decorator -> decorator.place(decoratorContext));
        }
        return true;
    }

    private void addCanopy(BlockPos pos, List<BlockPos> leaves, RandomSource rand) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x != 0 && y != 0 && z != 0 && rand.nextInt(3) != 0) {
                        continue;
                    }
                    leaves.add(pos.offset(x, y, z));
                }
            }
        }
    }

    private List<BlockPos> cleanLeavesArray(List<BlockPos> leaves, List<DirectionalBlockPos> logs) {
        List<BlockPos> logsPos = new ArrayList<>();
        for (DirectionalBlockPos log : logs) {
            logsPos.add(log.pos);
        }
        List<BlockPos> newLeaves = new ArrayList<>();
        for (BlockPos leaf : leaves) {
            if (!logsPos.contains(leaf)) {
                newLeaves.add(leaf);
            }
        }
        return newLeaves;
    }
}
