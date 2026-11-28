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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * 蓝花楹树。逐行翻译自 1.16.5 {@code JacarandaFeature}。
 *
 * <p>注意：1.18 版把 {@code cir1}/{@code cir2} 的角落随机（{@code !rand.nextBoolean()} 跳过）
 * 注释掉了，改变了树冠形状。本实现以 1.16.5 为基线，保留角落随机。
 */
public class JacarandaFeature extends Feature<TreeConfiguration> {

    public JacarandaFeature(Codec<TreeConfiguration> config) {
        super(config);
    }

    @Override
    public boolean place(FeaturePlaceContext<TreeConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rand = ctx.random();
        BlockPos origin = ctx.origin();
        TreeConfiguration config = ctx.config();

        int height = rand.nextInt(4) + 4;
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

        List<Direction> dirs = new ArrayList<>();
        dirs.add(Direction.NORTH);
        dirs.add(Direction.EAST);
        dirs.add(Direction.SOUTH);
        dirs.add(Direction.EAST);

        for (int i = 2; i <= height - 2; i++) {
            Direction dir = dirs.get(rand.nextInt(dirs.size()));
            dirs.remove(dir);
            addBranch(origin.above(i), dir, leaves, logs, rand);
        }
        addCanopy(origin.above(height), leaves, rand);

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

    private void addBranch(BlockPos pos, Direction dir, List<BlockPos> leaves, List<DirectionalBlockPos> logs, RandomSource rand) {
        logs.add(new DirectionalBlockPos(pos.relative(dir), dir));
        int i = rand.nextInt(3) - 1;
        BlockPos b2pos = pos.relative(dir, 2).relative(dir.getClockWise(), i);
        logs.add(new DirectionalBlockPos(b2pos, dir));
        addCanopy(b2pos, leaves, rand);
    }

    private void addCanopy(BlockPos pos, List<BlockPos> leaves, RandomSource rand) {
        cir1(pos.below(), leaves, rand);
        cir2(pos, leaves, rand);
        cir2(pos.above(), leaves, rand);
        cir1(pos.above(2), leaves, rand);
    }

    private void cir1(BlockPos pos, List<BlockPos> leaves, RandomSource rand) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (Math.abs(x) == 1 && Math.abs(z) == 1 && !rand.nextBoolean()) {
                    continue;
                }
                leaves.add(pos.offset(x, 0, z));
            }
        }
    }

    private void cir2(BlockPos pos, List<BlockPos> leaves, RandomSource rand) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) == 2 && Math.abs(z) == 2 && !rand.nextBoolean()) {
                    continue;
                }
                leaves.add(pos.offset(x, 0, z));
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
