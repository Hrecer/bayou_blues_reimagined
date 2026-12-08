package com.teamaurora.bayou_blues.core.terrablender;

import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.hanami.core.terrablender.HanamiRegion;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

public class BayouBluesTerraBlender {
    
    public static void register() {
        int bayouWeight = BayouBluesConfig.COMMON.bayouWeight.get();
        int abundanceWeight = BayouBluesConfig.COMMON.abundanceWeight.get();

        if (bayouWeight > 0) {
            Regions.register(new BayouBluesRegion("bayou_blues", bayouWeight));
        }

        // ── 花田（原 Abundance，已并入）──────────────────────────────────
        if (abundanceWeight > 0) {
            Regions.register(new FlowerRegion(abundanceWeight));
        }

        // ── 山樱森林（原 Hanami，已并入）────────────────────────────────
        // H1 注册空 addBiomes 的骨架 Region：TerraBlender 的 InitialLayer 会过滤掉不吐气候点
        // 的 Region，故此时不进入权重表、不稀释 bayou 份额。H6 填三道筛子后才真正生效。
        int yamazakuraWeight = BayouBluesConfig.COMMON.yamazakuraWeight.get();
        if (yamazakuraWeight > 0) {
            Regions.register(new HanamiRegion(yamazakuraWeight));
        }

        // ── Better Badlands 移植 ────────────────────────────────────────────────────────────
        // 这里【故意不注册】BayouBluesBadlandsRegion。原因见该类顶部注释，摘要：
        //   1. 原版 Better Badlands 不新增群系，只改 wooded_badlands 内部的特性，
        //      1.20.1 的正确对应物是 forge:biome_modifier（badlands_*.json），不是 Region；
        //   2. 注册额外 Region 会瓜分 TerraBlender 的 uniqueness 值域，把 bayou 的世界
        //      占比从 50% 压到 33%，而恒等映射的恶地 Region 功能收益为零。
        // 将来若要新增真正的恶地子群系，解除下面两行注释，并把 bayou_weight 相应调小：
        //   int badlandsWeight = BayouBluesConfig.COMMON.badlandsWeight.get();
        //   if (badlandsWeight > 0) Regions.register(new BayouBluesBadlandsRegion("badlands", badlandsWeight));
        
        SurfaceRuleManager.addSurfaceRules(
            SurfaceRuleManager.RuleCategory.OVERWORLD,
            BayouBlues.MOD_ID,
            BayouBluesSurfaceRuleData.makeRules()
        );
    }
}
