package com.teamaurora.bayou_blues.core.other;

import com.teamaurora.bayou_blues.common.util.ModUtil;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.world.level.block.Block;

/**
 * 堆肥与可燃注册。移植自 1.16.5 {@code FlowerCompat}，
 * 去掉 5 条仙人掌相关（萨瓜罗属 Better Badlands，由主模组负责）。
 */
public class FlowerCompat {

    private static Block block(String name) {
        return FlowerBlocks.get(name).get();
    }

    public static void registerCompostables() {
        // 薰衣草系
        ModUtil.registerCompostable(FlowerItems.LAVENDER.get(), 0.65F);
        ModUtil.registerCompostable(FlowerItems.LAVENDER_BLOSSOMS.get(), 0.65F);
        ModUtil.registerCompostable(block("lavender_blossom_carpet"), 0.65F);
        ModUtil.registerCompostable(block("lavender_basket"), 1.0F);
        // 蓝花楹
        ModUtil.registerCompostable(block("jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("budding_jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("flowering_jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("jacaranda_sapling"), 0.3F);
        ModUtil.registerCompostable(block("jacaranda_leaf_carpet"), 0.3F);
        ModUtil.registerCompostable(block("budding_jacaranda_leaf_carpet"), 0.3F);
        ModUtil.registerCompostable(block("flowering_jacaranda_leaf_carpet"), 0.3F);
        // 紫荆
        ModUtil.registerCompostable(block("redbud_leaves"), 0.3F);
        ModUtil.registerCompostable(block("budding_redbud_leaves"), 0.3F);
        ModUtil.registerCompostable(block("flowering_redbud_leaves"), 0.3F);
        ModUtil.registerCompostable(block("redbud_sapling"), 0.3F);
        ModUtil.registerCompostable(block("flowering_redbud_sapling"), 0.3F);
        ModUtil.registerCompostable(block("redbud_leaf_carpet"), 0.3F);
        ModUtil.registerCompostable(block("budding_redbud_leaf_carpet"), 0.3F);
        ModUtil.registerCompostable(block("flowering_redbud_leaf_carpet"), 0.3F);
        // 花
        ModUtil.registerCompostable(block("sunny_marigold"), 0.65F);
        ModUtil.registerCompostable(block("shady_marigold"), 0.65F);
        ModUtil.registerCompostable(FlowerBlocks.TALL_MARIGOLD.get(), 0.65F);
        ModUtil.registerCompostable(block("amaranthus"), 0.65F);
        ModUtil.registerCompostable(block("chicory"), 0.65F);
        ModUtil.registerCompostable(block("nemophila"), 0.65F);
        ModUtil.registerCompostable(block("purple_african_daisy"), 0.65F);
        ModUtil.registerCompostable(block("yellow_african_daisy"), 0.65F);
        // 杂项
        ModUtil.registerCompostable(FlowerItems.SUNFLOWER_SEEDS.get(), 0.3F);
        ModUtil.registerCompostable(block("sunflower_seed_sack"), 1.0F);

        // ── P11：七色雏菊（1.18 漏注，补）────────────────────────────────
        for (String color : new String[]{"pink", "purple", "magenta", "yellow", "orange", "red", "blue"}) {
            ModUtil.registerCompostable(block(color + "_daisy"), 0.65F);
        }
        // ── P11：新花 5 种（1.18 漏注，补）───────────────────────────────
        for (String flower : new String[]{"begonia", "carnation", "chrysanthemum", "dianthus", "heather"}) {
            ModUtil.registerCompostable(block(flower), 0.65F);
        }
        // ── P11：1.18 已注册的 4 条，搬过来 ─────────────────────────────
        ModUtil.registerCompostable(block("myosotis"), 0.65F);
        ModUtil.registerCompostable(block("fiddleneck"), 0.65F);
        ModUtil.registerCompostable(block("heliconia"), 0.65F);
        ModUtil.registerCompostable(block("pink_blossom_carpet"), 0.65F);
        ModUtil.registerCompostable(FlowerItems.PINK_BLOSSOMS.get(), 0.65F);
        // ── P11：1.18 漏注，补 ──────────────────────────────────────────
        ModUtil.registerCompostable(block("small_marigold"), 0.65F);
        ModUtil.registerCompostable(block("chicory_colony"), 0.65F);

        // ── 咖啡子系统：4 项 30%（对齐 WHEAT_SEEDS / BEETROOT_SEEDS）──────
        // 烘焙咖啡豆与三款饮品不堆肥：脱水食物与液体，同原版逻辑。
        ModUtil.registerCompostable(FlowerItems.COFFEE_SEEDS.get(), 0.3F);
        ModUtil.registerCompostable(FlowerItems.COFFEE_BEANS.get(), 0.3F);
        ModUtil.registerCompostable(FlowerItems.GROUND_COFFEE.get(), 0.3F);
        ModUtil.registerCompostable(FlowerItems.GROUND_CHICORY.get(), 0.3F);
        // ── P11：蓝花楹变种（1.18 已注册，搬）──────────────────────────
        ModUtil.registerCompostable(block("blue_jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("budding_blue_jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("flowering_blue_jacaranda_leaves"), 0.3F);
        ModUtil.registerCompostable(block("blue_jacaranda_sapling"), 0.3F);
        // ── P11：热带草类（1.18 漏注，补）───────────────────────────────
        ModUtil.registerCompostable(block("tropical_grass"), 0.3F);
        ModUtil.registerCompostable(block("tropical_fern"), 0.3F);
        // ── P11 补丁：通贝里（Minecraft 原版数值，1.16.5/1.18 上游均漏）─────
        // vanilla: minecraft:vine = 0.5；minecraft:jungle_leaves = 0.3
        ModUtil.registerCompostable(block("thunbergia_vine"), 0.5F);
        ModUtil.registerCompostable(block("thunbergia_jungle_leaves"), 0.3F);
    }

    public static void registerFlammables() {
        // 薰衣草系
        ModUtil.registerFlammable(block("lavender_blossom_carpet"), 30, 60);
        ModUtil.registerFlammable(block("lavender_basket"), 5, 20);
        // 蓝花楹
        ModUtil.registerFlammable(block("jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("flowering_jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("budding_jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("jacaranda_log"), 5, 5);
        ModUtil.registerFlammable(block("jacaranda_wood"), 5, 5);
        ModUtil.registerFlammable(block("stripped_jacaranda_log"), 5, 5);
        ModUtil.registerFlammable(block("stripped_jacaranda_wood"), 5, 5);
        ModUtil.registerFlammable(block("jacaranda_planks"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_slab"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_stairs"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_fence"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_fence_gate"), 5, 20);
        ModUtil.registerFlammable(block("vertical_jacaranda_planks"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("budding_jacaranda_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("flowering_jacaranda_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("jacaranda_vertical_slab"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_bookshelf"), 30, 20);
        if (FlowerBlocks.JACARANDA_BEEHIVE != null) {
            ModUtil.registerFlammable(FlowerBlocks.JACARANDA_BEEHIVE.get(), 5, 20);
        }
        ModUtil.registerFlammable(block("jacaranda_post"), 5, 20);
        ModUtil.registerFlammable(block("stripped_jacaranda_post"), 5, 20);
        ModUtil.registerFlammable(block("jacaranda_hedge"), 5, 20);
        ModUtil.registerFlammable(block("budding_jacaranda_hedge"), 5, 20);
        ModUtil.registerFlammable(block("flowering_jacaranda_hedge"), 5, 20);
        // 紫荆
        ModUtil.registerFlammable(block("redbud_leaves"), 30, 60);
        ModUtil.registerFlammable(block("budding_redbud_leaves"), 30, 60);
        ModUtil.registerFlammable(block("flowering_redbud_leaves"), 30, 60);
        ModUtil.registerFlammable(block("redbud_log"), 5, 5);
        ModUtil.registerFlammable(block("flowering_redbud_log"), 5, 5);
        ModUtil.registerFlammable(block("flowering_redbud_wood"), 5, 5);
        ModUtil.registerFlammable(block("redbud_wood"), 5, 5);
        ModUtil.registerFlammable(block("stripped_redbud_log"), 5, 5);
        ModUtil.registerFlammable(block("stripped_redbud_wood"), 5, 5);
        ModUtil.registerFlammable(block("redbud_planks"), 5, 20);
        ModUtil.registerFlammable(block("redbud_slab"), 5, 20);
        ModUtil.registerFlammable(block("redbud_stairs"), 5, 20);
        ModUtil.registerFlammable(block("redbud_fence"), 5, 20);
        ModUtil.registerFlammable(block("redbud_fence_gate"), 5, 20);
        ModUtil.registerFlammable(block("vertical_redbud_planks"), 5, 20);
        ModUtil.registerFlammable(block("redbud_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("budding_redbud_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("flowering_redbud_leaf_carpet"), 30, 60);
        ModUtil.registerFlammable(block("redbud_vertical_slab"), 5, 20);
        ModUtil.registerFlammable(block("redbud_bookshelf"), 30, 20);
        if (FlowerBlocks.REDBUD_BEEHIVE != null) {
            ModUtil.registerFlammable(FlowerBlocks.REDBUD_BEEHIVE.get(), 5, 20);
        }
        ModUtil.registerFlammable(block("redbud_post"), 5, 20);
        ModUtil.registerFlammable(block("stripped_redbud_post"), 5, 20);
        ModUtil.registerFlammable(block("redbud_hedge"), 5, 20);
        ModUtil.registerFlammable(block("budding_redbud_hedge"), 5, 20);
        ModUtil.registerFlammable(block("flowering_redbud_hedge"), 5, 20);
        // 杂项
        ModUtil.registerFlammable(block("sunflower_seed_sack"), 5, 20);

        // ── P11：蓝花楹变种 3 树叶 + 粉色花瓣地毯（各 30/60）──────────────
        ModUtil.registerFlammable(block("blue_jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("budding_blue_jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("flowering_blue_jacaranda_leaves"), 30, 60);
        ModUtil.registerFlammable(block("pink_blossom_carpet"), 30, 60);

        // ══ P11 补丁：严格照 Minecraft 1.20.1 原版数值 ═══════════════════
        // 上游 1.16.5/1.18 的 AbundanceData 系统性漏了这些；以下全部以
        // Minecraft 原版 ComposterBlock / FireBlock 的字节码数值为准，不是照抄上游。
        //
        // 树叶：vanilla *_leaves = 30/60（10 个树叶里唯一缺的就是通贝里）
        ModUtil.registerFlammable(block("thunbergia_jungle_leaves"), 30, 60);
        // 藤：vanilla minecraft:vine = 15/100（不是树叶的 30/60）
        ModUtil.registerFlammable(block("thunbergia_vine"), 15, 100);
        // 草/蕨：vanilla grass / fern / tall_grass / large_fern = 60/100
        ModUtil.registerFlammable(block("tropical_grass"), 60, 100);
        ModUtil.registerFlammable(block("tropical_fern"), 60, 100);
        ModUtil.registerFlammable(block("lavender"), 60, 100);
        ModUtil.registerFlammable(block("tall_lavender"), 60, 100);
        // 花：vanilla 所有单格/双格花 = 60/100
        for (String flower : new String[]{
                "pink_daisy", "purple_daisy", "magenta_daisy", "yellow_daisy",
                "orange_daisy", "red_daisy", "blue_daisy",
                "begonia", "carnation", "chrysanthemum", "dianthus", "heather",
                "myosotis", "fiddleneck", "heliconia",
                "amaranthus", "chicory", "chicory_colony", "nemophila",
                "purple_african_daisy", "yellow_african_daisy",
                "sunny_marigold", "shady_marigold", "tall_marigold", "small_marigold"}) {
            ModUtil.registerFlammable(block(flower), 60, 100);
        }
    }
}
