package com.teamaurora.bayou_blues.common.util;

import com.teamaurora.bayou_blues.core.other.tags.FlowerBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author JustinPlayzz
 * @author Steven
 * @author ebo2022
 */
public final class TreeUtil {
    public static void placeDirectionalLogAt(LevelWriter level, BlockPos pos, Direction direction, RandomSource rand, TreeConfiguration config) {
        setForcedState(level, pos, config.trunkProvider.getState(rand, pos).setValue(RotatedPillarBlock.AXIS, direction.getAxis()));
    }

    /**
     * 按真实原木距离放置树叶：邻居原木为距离 1，向外逐级 +1；距离超过 6 的孤立叶
     * 直接不放置，避免区块加载后 LeavesBlock 腐烂并把树苗/木棍爆成水面掉落物。
     * 返回实际放置的坐标，供装饰器使用，避免垂叶/须藓/藤蔓挂到空气上。
     */
    public static List<BlockPos> placeLeaves(WorldGenLevel world, List<BlockPos> leaves, List<DirectionalBlockPos> logs,
                                             RandomSource rand, TreeConfiguration config) {
        Set<BlockPos> logSet = new HashSet<>();
        for (DirectionalBlockPos log : logs) {
            logSet.add(log.pos);
        }
        Set<BlockPos> leafSet = new HashSet<>();
        for (BlockPos leaf : leaves) {
            if (isAirOrLeaves(world, leaf)) {
                leafSet.add(leaf);
            }
        }
        Map<BlockPos, Integer> distances = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos log : logSet) {
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = log.relative(dir);
                if (leafSet.contains(neighbor) && !distances.containsKey(neighbor)) {
                    distances.put(neighbor, 1);
                    queue.add(neighbor);
                }
            }
        }
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            int distance = distances.get(pos);
            if (distance >= 6) continue;
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = pos.relative(dir);
                if (leafSet.contains(neighbor) && !distances.containsKey(neighbor)) {
                    distances.put(neighbor, distance + 1);
                    queue.add(neighbor);
                }
            }
        }
        List<BlockPos> placed = new ArrayList<>();
        for (BlockPos leaf : leaves) {
            Integer distance = distances.get(leaf);
            if (distance == null) continue;
            setForcedState(world, leaf, config.foliageProvider.getState(rand, leaf).setValue(LeavesBlock.DISTANCE, distance));
            placed.add(leaf);
        }
        return placed;
    }

    public static void placeLeafAt(LevelSimulatedRW world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        if (isAirOrLeaves(world, pos)) {
            setForcedState(world, pos, config.foliageProvider.getState(rand, pos).setValue(LeavesBlock.DISTANCE, 1));
        }
    }

    public static void setForcedState(LevelWriter world, BlockPos pos, BlockState state) {
        world.setBlock(pos, state, 18);
    }

    public static boolean isAir(LevelSimulatedReader level, BlockPos pos) {
        if (!(level instanceof BlockGetter)) {
            return level.isStateAtPosition(pos, BlockState::isAir);
        } else {
            return level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::isAir);
        }
    }

    public static boolean isAirOrLeaves(LevelSimulatedReader level, BlockPos pos) {
        // 1.16.5 上游用 canBeReplacedByLeaves：空气、树叶，以及草/花/雪层等可替换方块都算可放。
        return level.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced());
    }

    /**
     * 树干放置校验用的宽容判定：除空气/树叶外，还接受【本模组的原木】。
     *
     * <h2>为什么需要它（截断树复盘，2026-09-15）</h2>
     * 区块装饰（features 阶段）是逐方块 setBlock 的长过程，随时可能被中断
     * （玩家在生成完成前退出游戏、服务端崩溃等）。中断时区块带着已写入的部分
     * 树方块按当前状态（carvers 等被保存），下次进入世界时装饰阶段重跑：
     * <ul>
     *   <li>树干放置本身是强制覆盖（setForcedState），残留原木会被重新写入；</li>
     *   <li>但【校验】用的是 isAirOrLeaves——残留的本模组原木既不是空气也不是树叶，
     *       直接判定位置被占用 ⇒ 整棵树放弃放置 ⇒ 半截树永久固化在已完成区块里。</li>
     * </ul>
     * 把本模组的原木视为可通过后，二次装饰会完整重放同一棵树（随机序列按
     * 区块位置播种，基本可复现），截断树被补全；外来方块（石头、结构、其他模组
     * 的方块）依旧照旧放弃，不影响防重叠设计。树叶无需处理：placeLeafAt 本就
     * 允许覆盖树叶，且游离的残留树叶会因距离衰减自然消失。
     *
     * <p>白名单统一走 {@code bayou_blues:tree_logs}（丝柏/蓝花楹/紫荆三套木材的原木与木），
     * 不再按树种分 tag —— 四种树的断树补全需求完全一致，分开写只会让加新树种时漏改。
     */
    public static boolean isValidTrunkPosition(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state ->
                state.isAir()
                        || state.is(BlockTags.LEAVES)
                        || state.canBeReplaced()
                        || state.is(FlowerBlockTags.TREE_LOGS));
    }

    public static void setDirtAt(LevelAccessor level, BlockPos pos) {
        Block block = level.getBlockState(pos).getBlock();
        if (block == Blocks.GRASS_BLOCK || block == Blocks.FARMLAND) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 18);
        }
    }

    public static boolean isValidGround(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(Blocks.GRASS_BLOCK) || state.is(BlockTags.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.FARMLAND);
    }

}
