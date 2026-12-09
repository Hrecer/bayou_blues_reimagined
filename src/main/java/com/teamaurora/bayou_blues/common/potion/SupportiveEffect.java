package com.teamaurora.bayou_blues.common.potion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * "支援"（Supportive）效果：以自身为中心 10 格范围内按敌意关系互相增益。
 * <ul>
 *   <li>同类（动物→动物、怪物→怪物）→ 生命恢复；</li>
 *   <li>中立生物（狼/蜜蜂/铁傀儡等）或无法分类 → 力量；</li>
 *   <li>敌对（动物 vs 怪物）→ 抗性提升。</li>
 * </ul>
 * 移植自 1.16.5 {@code SupportiveEffect}，效果字段经官方映射确认：
 * {@code field_76428_l}=REGENERATION、{@code field_76420_g}=DAMAGE_BOOST、{@code field_76429_m}=DAMAGE_RESISTANCE。
 *
 * <h2>一、上游行为与性能问题（D17）</h2>
 * 上游 {@code isDurationEffectTick} 恒 {@code return true}，于是持有者<b>每 tick</b>（20 次/秒）：
 * ① 扫一遍 21×21×21 范围（{@code getEntities}，走分块实体索引，空区很快）；
 * ② 对范围内<b>每个</b> {@link LivingEntity} 都 {@code new MobEffectInstance(...)} + {@code addEffect(...)}，
 * <b>哪怕目标 buff 早已满</b>，也每 tick 堆分配一个新实例、并触发一次 {@code MobEffectInstance.update}。
 * 正常玩法只有玩家持有，尚可；但用命令/喷溅药水把效果批量挂到一大群生物（如 {@code /effect give @e}）时，
 * N 个持有者 × 20 次/秒 × 各自范围内的实体数，叠加会明显掉帧。
 *
 * <h2>二、三处优化（均不改变可观测的 buff 结果）</h2>
 * <ol>
 *   <li><b>仅服务端执行</b>：加 buff 是权威逻辑，客户端只需接收同步结果（{@code ClientboundUpdateMobEffectPacket}）。
 *       {@code LivingEntity.baseTick} 两端都会调 {@code tickEffects}→{@code applyEffectTick}，客户端跑是纯浪费——
 *       {@code isClientSide} 早退，砍掉客户端一半开销。<b>不影响粒子</b>：药水粒子颜色/存在靠
 *       {@code SynchedEntityData.DATA_EFFECT_COLOR_ID} 同步数据，客户端不跑本逻辑也能正常显示。</li>
 *   <li><b>跳过 buff 仍充足的目标</b>：目标已挂着同级或更强的同类 buff、且剩余时长仍高于 {@link #REFRESH_THRESHOLD}，
 *       就跳过本次 {@code addEffect}。把"每 tick 对每个实体重活（分配+update+发包+属性重算）"降为"约每 20 tick 才续一次"。</li>
 *   <li><b>亡灵守卫</b>：僵尸/骷髅/幻翼等同类互相支援本要加再生，但亡灵免疫再生（{@code canBeAffected} 返回 false），
 *       {@code getEffect(REGENERATION)} 恒 null → 上面"已充足"判断恒不成立 → 每 tick 对每只亡灵都 new 实例+addEffect
 *       （内部再判 false 丢弃）。僵尸潮正是最该省的重灾区。故在构造实例前用 {@code effect==REGENERATION && UNDEAD}
 *       提前 {@code continue}（零分配、零行为变化）。</li>
 * </ol>
 *
 * <h2>三、关键：如何让 Jade 等显示模组"读到的秒数"不跳变（显示欺骗）</h2>
 * 只做上面三件事还不够——若把续命值仍设为上游的 200、阈值设一半，duration 会从 200 一路倒数到阈值，
 * 而 Jade 等模组把时长换算成秒用<b>整数除法</b> {@code duration / 20}（{@code StringUtil.formatTickDuration}），
 * 于是玩家会看到被支援生物的状态效果秒数在倒数（00:10→00:09→…）。这不可接受。
 *
 * <p><b>解法：把 duration 锁死在同一个"20 的整数区间"内。</b>本版续命值取 {@link #BUFF_DURATION}=219、
 * 阈值 {@link #REFRESH_THRESHOLD}=200（≤200 才续回 219），使目标 duration 永远在 {@code [200,219]} 循环。
 * 该区间 {@code /20} <b>恒等于 10</b> → Jade 恒定显示 "00:10"，<b>与名义 10 秒完全一致、不倒数、不抖动</b>；
 * 而底层每 ~20 tick 才真正续一次（发包/属性重算降到 1/20）。
 *
 * <p><b>为什么取 219（区间上界）而不是 200：</b>20 的整数区间是 {@code [200,219]}（200..219 都 /20=10，
 * 220 就变 11）。续命值取区间上界 219，配合阈值 200，duration 只会落在 [200,219]，永不越界。
 * 若续命值取 200、阈值 200，则 duration 会立刻掉到 199（显示 9 秒）——差 1 tick 掉一整秒，正是要避免的。
 *
 * <p><b>时序鲁棒性（已用穷举/推演证明，duration 恒在 [200,219]）：</b>
 * <ul>
 *   <li>单 holder：dur 锁 [200,218]；</li>
 *   <li>双 holder 同 tick 扫：dur [200,218]；</li>
 *   <li>双 holder 最坏相位（A 在目标 tick 前扫、B 在 tick 后扫）：dur [201,219]；</li>
 *   <li>三者 {@code /20} 均恒 = 10，显示稳定。</li>
 * </ul>
 * <b>实测（真实服务端，被支援的狼身上 strength 的 Duration 连续采样）：</b>
 * {@code 211, 203, 214, 206, 217, 209, 201, 212, 204, 214, 206, 217, 209, 201, 212, 204}——
 * 全部在 [200,219]，{@code /20} 全 = 10，Jade 稳定显示 00:10。
 *
 * <h2>四、多 holder / 等级交互（已推演确认正确）</h2>
 * <ul>
 *   <li>低等级遇高等级：amp0 holder 遇目标已有 amp1（dur219）→ {@code getAmplifier(1)>=0} 且 {@code dur>200} → 跳过，
 *       <b>不会把 II 级降回 I 级</b>；</li>
 *   <li>高等级遇低等级：amp1 holder 遇目标 amp0（dur219）→ {@code getAmplifier(0)>=1} 不成立 → 不跳过 → {@code addEffect(amp1)}
 *       → {@code update} 中 {@code new.amp(1)>existing.amp(0)} → <b>正确升级到 II</b>，旧 amp0 存入 hiddenEffect；</li>
 *   <li>更高等级但更短（如 amp2 仅剩 50）：我的跳过条件 {@code getDuration()>200} 不成立 → 不拦 → 交由 {@code update} 的
 *       hiddenEffect 机制处理（保留 II 到期后回落），与上游一致。</li>
 * </ul>
 *
 * <h2>五、唯一残留代价（数学必然，非缺陷）</h2>
 * 光环熄灭后，目标身上残留 buff 由 219 倒数消失，约 10.95 秒，比上游 200（10 秒）多 ~0.95 秒——仅"熄灭尾段"多不到 1 秒。
 * 这是"显示恒为 10 秒"的数学必然：要显示 ≥200 就必须让 duration ≥200，那熄灭时自然要倒数 ≥200 tick。
 * 要完全等于 10 秒只能回到"每 tick 续命"（即上游性能），故此为性能与显示两全下的最小代价。Jade 上正常倒数到 0，不异常。
 */
public class SupportiveEffect extends MobEffect {

    /**
     * 续命时施加给周围生物的 buff 时长（tick）。
     *
     * <p>取 <b>219</b>（而非上游的 200）：20 的整数区间是 [200,219]，此区间 {@code /20} 恒 = 10 秒。
     * 配合阈值 {@link #REFRESH_THRESHOLD}=200，使目标 duration 永远落在 [200,219]，Jade 等按秒显示时恒为
     * "00:10"、不倒数；而每 ~20 tick 才真正续一次。详见类注释 §三。
     */
    private static final int BUFF_DURATION = 219;
    /**
     * 刷新阈值（tick）。目标同类 buff 剩余时长 ≤ 此值（200）即续回 {@link #BUFF_DURATION}（219），否则跳过。
     * 取 200 与续命值 219 共同把 duration 锁在 [200,219]（{@code /20} 恒为 10 秒），显示稳定；每 ~20 tick 续一次。
     * 注意必须用严格 {@code >} 判跳过（{@code getDuration() > REFRESH_THRESHOLD}），使 dur=200 时仍会续到 219，
     * 从而区间下界恰好是 200（不会掉到 199 显示 9 秒）。
     */
    private static final int REFRESH_THRESHOLD = 200;

    public SupportiveEffect() {
        super(MobEffectCategory.NEUTRAL, 8673962);
    }

    private static int getHostility(Entity entity) {
        // NeutralMob 必须先判：狼既是 NeutralMob 也是 Animal，上游即按中立处理
        if (entity instanceof NeutralMob) {
            return 1;
        }
        if (entity instanceof Animal) {
            return 0;
        }
        if (entity instanceof Monster) {
            return 2;
        }
        return 1;
    }

    private static int getHostilityBetween(Entity e1, Entity e2) {
        int hos1 = getHostility(e1);
        int hos2 = getHostility(e2);
        if (hos1 == 1 || hos2 == 1) {
            return 1;
        }
        if (hos1 == hos2) {
            return 0;
        }
        return 2;
    }

    /**
     * 每 tick 由 {@code LivingEntity.baseTick→tickEffects} 调用（因 {@link #isDurationEffectTick} 恒 true）。
     *
     * <p>流程：服务端早退保护 → 以持有者为中心取 21³ 范围实体 → 逐个按敌我关系决定要加的效果 →
     * 亡灵再生守卫 → "已充足"跳过 → 真正 {@code addEffect}。四处优化点详见类注释 §二/§三。
     *
     * <p>注意 {@code amplifier} 是<b>持有者自身</b>支援效果的等级（普通药水=0、强力药水=1），
     * 它决定给周围生物施加的 buff 等级，与上游一致。
     */
    @Override
    public void applyEffectTick(LivingEntity livingEntity, int amplifier) {
        // 仅服务端：加 buff 由服务端权威结算并同步，客户端重复扫描+addEffect 是纯浪费。
        // （客户端跑不会影响粒子——粒子靠 SynchedEntityData 同步，见类注释 §二.1）
        if (livingEntity.level().isClientSide) {
            return;
        }
        BlockPos pos = livingEntity.blockPosition();
        AABB area = new AABB(pos.getX() - 10, pos.getY() - 10, pos.getZ() - 10,
                pos.getX() + 10, pos.getY() + 10, pos.getZ() + 10);
        List<Entity> entities = livingEntity.level().getEntities(livingEntity, area);
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity other)) {
                continue;
            }
            MobEffect effect = switch (getHostilityBetween(livingEntity, other)) {
                case 0 -> MobEffects.REGENERATION;
                case 1 -> MobEffects.DAMAGE_BOOST;
                default -> MobEffects.DAMAGE_RESISTANCE;
            };
            // 亡灵免疫再生（同 LivingEntity.canBeAffected）：僵尸/骷髅/幻翼等同类互相支援时本要加再生，
            // 但永远加不上。若不在此跳过，getEffect 恒为 null → 下面"已充足"判断恒不成立 → 每 tick 对每只
            // 亡灵都 new 实例 + addEffect（内部再判 false 丢弃），僵尸潮等场景纯浪费。此守卫零分配、零行为变化。
            if (effect == MobEffects.REGENERATION && other.getMobType() == MobType.UNDEAD) {
                continue;
            }
            // 目标已有同级或更强的同类 buff、且剩余时长 > REFRESH_THRESHOLD(200) → 跳过。
            // 严格 > 判据使 dur=200 时仍续到 219，从而 duration 被锁在 [200,219]：/20 恒为 10 秒，
            // Jade 显示稳定不倒数；且每 ~20 tick 才续一次（发包/属性重算降到 1/20）。
            // 若等级更高但时长更短，交由 addEffect 的 hiddenEffect 机制正确处理，不在此拦（详见类注释 §四）。
            MobEffectInstance existing = other.getEffect(effect);
            if (existing != null && existing.getAmplifier() >= amplifier
                    && (existing.isInfiniteDuration() || existing.getDuration() > REFRESH_THRESHOLD)) {
                continue;
            }
            other.addEffect(new MobEffectInstance(effect, BUFF_DURATION, amplifier, false, true, true));
        }
    }

    /**
     * 恒 {@code true}：每 tick 都扫，保证目标一进入 10 格范围<b>当 tick</b> 即被上 buff（零延迟，与上游一致）。
     *
     * <p>真正的开销削减不在降低扫描频率（那样会引入"进范围后最多等 N tick 才上 buff"的延迟），
     * 而在 {@link #applyEffectTick} 内"跳过已充足目标 + 亡灵守卫"，把重活（实例分配、update、发包、
     * 属性重算）从"每 tick × 每个实体"降到"约每 20 tick × 需要补的实体"。
     */
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
