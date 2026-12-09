package com.teamaurora.bayou_blues.core.other;

import com.teamaurora.bayou_blues.common.block.badlands.KindlingBurnData;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 引火物燃烧链的世界级调度入口（D18）。
 *
 * <p>每 {@link ServerLevel} 每 tick（{@link TickEvent.Phase#END}）驱动一次
 * {@link KindlingBurnData#tick}，处理"到点烧毁 + 无限接力传播"。仅服务端（{@code ServerLevel} 判断）。
 *
 * <p>选择 {@code LevelTickEvent} 而非 {@code ServerTickEvent}：前者天然区分维度、直接给 {@code level}，
 * 正好对应"每 level 一份 {@link KindlingBurnData}"的存储粒度。{@code Phase.END} 保证在方块/实体更新之后
 * 处理，避免与当 tick 的方块更新相互干扰。
 */
@Mod.EventBusSubscriber(modid = BayouBlues.MOD_ID)
public final class KindlingEvents {

    private KindlingEvents() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (event.level instanceof ServerLevel serverLevel) {
            KindlingBurnData.get(serverLevel).tick(serverLevel);
        }
    }
}
