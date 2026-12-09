package com.teamaurora.bayou_blues.common.block.badlands;

import com.teamaurora.bayou_blues.core.registry.BayouBluesParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 引火物燃烧链的<b>世界级集中调度器</b>（D18）。
 *
 * <h2>为什么不再用原版 {@code scheduleTick}</h2>
 * 1.16.5/旧移植版用"每方块 {@code Level.scheduleTick}"驱动燃烧链，有两处硬伤：
 * <ol>
 *   <li><b>21 格硬上限</b>：{@code tickKindling} 里 {@code if (dist < 21)}，{@code BURN_DISTANCE} 属性范围也是
 *       {@code 0..21}。超过 21 格的链在第 22 格起<b>永远不烧</b>（实测 40 格链只烧 21 格就停 → 用户反馈的
 *       "明明连起来了却烧到一半熄灭"）。</li>
 *   <li><b>{@code scheduleTick} 按 (pos, block) 去重</b>：{@code ScheduledTick} 的唯一键是"位置+方块类型"，
 *       同一方块多次排程只留一个；且 {@code onPlace} 无条件排程 + 显式排程容易撞车，导致 tick 被静默吞掉。</li>
 * </ol>
 * 本类参考 Better Badlands 1.18 的 {@code KindlingTickerManager}/{@code KindlingTickSavedData} 思路，
 * 用 1.20.1 原生 {@code SavedData} + Forge {@code LevelTickEvent} 重写为<b>世界级集中调度</b>：
 * <ul>
 *   <li>每个 {@link ServerLevel} 一个本数据实例（{@code getDataStorage}），<b>自动存盘</b>：重启/重载后续烧；</li>
 *   <li>用 {@code Map<BlockPos, Long>} 记录"位置 → 该格应烧毁并传播的绝对 gameTime"，<b>按位置去重天然防环</b>；</li>
 *   <li>每 level tick 只遍历"正在燃烧"的集合（数量有限），<b>不全图扫描</b>；</li>
 *   <li>用 {@link #hasChunksAt} 检查区块，未加载则保留待烧（加载后继续）。</li>
 * </ul>
 *
 * <h2>如何做到"无限接力"且"严格保持当前速度"</h2>
 * 旧实现速度 = 每代 {@code TO_SCHEDULE = 30} tick（实测 20 格链约 28.5s，即 30t/格）。本类用
 * {@link #BURN_TIME}=30：{@code ignite} 时记录 {@code trigger = gameTime + 30}；到达 trigger 的那一 tick
 * 该格"烧毁 + 向 6 邻居传播"，邻居再各自 {@code +30}。于是每代推进间隔恰为 30 tick，<b>与旧实现逐格速度一致</b>，
 * 但<b>没有 21 格上限</b>——链有多长就接力多远。
 *
 * <p>注意：旧实现"烧毁"比"传播"晚约 1 tick（{@code getEquation}=0 的排程），本类合并为同一 tick，
 * 对观感无影响（差 0.05s），传播节奏 30t/格 严格不变。
 */
public class KindlingBurnData extends SavedData {

    /** 从点燃到"烧毁并传播下一格"的 tick 数。与旧实现 {@code TO_SCHEDULE} 一致（30 tick = 1.5 秒/格）。 */
    public static final int BURN_TIME = 30;

    private static final String KEY = "bayou_blues_kindling";
    private static final String TAG_LIST = "burning";
    private static final String TAG_POS = "pos";
    private static final String TAG_TICK = "tick";

    /** 位置 → 应烧毁并传播的绝对 gameTime。 */
    private final Map<BlockPos, Long> burning = new HashMap<>();

    public KindlingBurnData() {}

    /** 取得（或创建）某 {@link ServerLevel} 的燃烧调度数据。 */
    public static KindlingBurnData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                KindlingBurnData::load, KindlingBurnData::new, KEY);
    }

    private static KindlingBurnData load(CompoundTag tag) {
        KindlingBurnData data = new KindlingBurnData();
        ListTag list = tag.getList(TAG_LIST, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            data.burning.put(BlockPos.of(entry.getLong(TAG_POS)), entry.getLong(TAG_TICK));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, Long> e : this.burning.entrySet()) {
            CompoundTag entry = new CompoundTag();
            entry.putLong(TAG_POS, e.getKey().asLong());
            entry.putLong(TAG_TICK, e.getValue());
            list.add(entry);
        }
        tag.put(TAG_LIST, list);
        return tag;
    }

    /**
     * 把某格加入燃烧队列（若尚未在队列）。返回 {@code true} 表示本次新加入（调用方据此决定是否设置
     * {@code BURN_DISTANCE=1} 的状态/触发方块更新），{@code false} 表示已在队列（幂等，防重入/防环）。
     */
    public boolean ignite(ServerLevel level, BlockPos pos) {
        BlockPos immutable = pos.immutable();
        if (this.burning.containsKey(immutable)) {
            return false;
        }
        this.burning.put(immutable, level.getGameTime() + BURN_TIME);
        this.setDirty();
        return true;
    }

    /** 每 level tick 调用一次（由 {@code KindlingEvents} 在 {@code LevelTickEvent.End} 触发）。 */
    public void tick(ServerLevel level) {
        if (this.burning.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        // 先收集到期的，再从 map 移除；随后统一处理（处理中可能向 map 追加邻居，避免并发修改）。
        List<BlockPos> due = new ArrayList<>();
        Iterator<Map.Entry<BlockPos, Long>> it = this.burning.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, Long> e = it.next();
            if (now >= e.getValue()) {
                due.add(e.getKey());
                it.remove();
            }
        }
        if (due.isEmpty()) {
            return;
        }
        this.setDirty();
        for (BlockPos pos : due) {
            this.burnStep(level, pos);
        }
    }

    /** 某一格到达燃烧时间：先向邻居传播（无限接力），再烧毁自身（粒子/音效/变空气或留火）。 */
    private void burnStep(ServerLevel level, BlockPos pos) {
        // 区块未加载：保留待烧（下一 tick 重试），避免玩家离开后链丢失。
        if (!level.hasChunksAt(pos, pos)) {
            this.burning.put(pos.immutable(), level.getGameTime() + 1);
            this.setDirty();
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof IKindling)) {
            return; // 方块已被破坏/替换，直接丢弃该队列项
        }

        // ① 向 6 邻居传播（无限接力：无 21 格上限，靠 map 去重防环）。
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            if (!level.hasChunksAt(neighborPos, neighborPos)) {
                // 邻居在未加载区块：不能 getBlockState（会强制加载）也无法确认是否引火物，
                // 但仍预约进队列（ignite 只写 map、不读方块、不加载）。等其区块加载后由 burnStep 处理：
                // 是引火物则继续接力，不是则被 burnStep 的 instanceof 判断丢弃。这样链不会在区块边界断掉。
                this.ignite(level, neighborPos);
                continue;
            }
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof IKindling) {
                // 只要邻居不在队列就补入队（不论其 BURN_DISTANCE 是否已>0）：
                // 防止"状态残留 BURN_DISTANCE=1 却不在队列"的方块永不烧毁（存档加载/外部 setBlock 造成）。
                if (!this.burning.containsKey(neighborPos) && this.ignite(level, neighborPos)) {
                    if (neighbor.getValue(IKindling.BURN_DISTANCE) == 0) {
                        level.setBlock(neighborPos, neighbor.setValue(IKindling.BURN_DISTANCE, 1), 3);
                    }
                }
            } else if (neighbor.getBlock() instanceof TntBlock) {
                neighbor.getBlock().onCaughtFire(neighbor, level, neighborPos, dir.getOpposite(), null);
            }
        }

        // ② 烧毁自身：粒子 + 音效 + 变空气；若邻接可燃方块则在自身位置留下火。
        VoxelShape shape = state.getShape(level, pos);
        double x = pos.getX() + Math.min(shape.max(Direction.Axis.X), level.random.nextDouble()) * 0.1D;
        double y = pos.getY() + Math.min(shape.max(Direction.Axis.Y), level.random.nextDouble());
        double z = pos.getZ() + Math.min(shape.max(Direction.Axis.Z), level.random.nextDouble()) * 0.1D;
        level.sendParticles(ParticleTypes.LAVA, x, y, z, level.random.nextInt(5) + 1,
                level.random.nextFloat(), level.random.nextFloat(), level.random.nextFloat(), 0.0D);
        level.sendParticles(BayouBluesParticles.TWIG.get(), x, y, z, level.random.nextInt(10) + 5,
                level.random.nextFloat(), level.random.nextFloat(), level.random.nextFloat(), 0.0D);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.playSound(null, pos, SoundEvents.GENERIC_BURN, SoundSource.PLAYERS, 1.0F,
                level.random.nextFloat() * 0.4F + 0.8F);
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            // 未加载区块的邻居不 getBlockState（会强制加载）；反正该区块没加载，玩家也看不到留火。
            if (!level.hasChunksAt(neighborPos, neighborPos)) {
                continue;
            }
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.isFlammable(level, neighborPos, direction.getOpposite())) {
                level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                if (neighbor.getBlock() instanceof TntBlock) {
                    level.setBlock(neighborPos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}
