package com.teamaurora.bayou_blues.core;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public class BayouBluesConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;
    
    public static class Common {
        public final ForgeConfigSpec.ConfigValue<Integer> lilyBonemealBehavior;
        public final ForgeConfigSpec.ConfigValue<Boolean> doLiliesSpawn;
        public final ForgeConfigSpec.ConfigValue<Integer> bayouWeight;
        public final ForgeConfigSpec.ConfigValue<Integer> abundanceWeight;
        public final ForgeConfigSpec.ConfigValue<Integer> yamazakuraWeight;
        public final ForgeConfigSpec.ConfigValue<Boolean> doSmallDarkOaksSpawn;
        public final ForgeConfigSpec.ConfigValue<Boolean> whitelist;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> flowerBiomes;
        public final ForgeConfigSpec.ConfigValue<Boolean> capsStrippable;
        public final ForgeConfigSpec.ConfigValue<Boolean> foodObtainable;
        
        Common(ForgeConfigSpec.Builder builder) {
            builder.comment("Common configurations for Bayou Blues")
                .push("common");
            
            builder.comment("Lily flower configuration").push("lily_flowers");
            
            this.lilyBonemealBehavior = builder.comment(
                "Lily bonemeal behavior. 0=none. 1=bonemealing lily pad grows lily flowers. 2=bonemealing lily flower gives you more of it.")
                .define("lily_bonemeal_behavior", 1);
            this.doLiliesSpawn = builder.define("lily_flower_spawns", true);
            
            builder.pop();

            // ── Better Badlands 移植内容 ──────────────────────────────────────────
            builder.comment("Better Badlands (ported) configuration").push("better_badlands");

            this.doSmallDarkOaksSpawn = builder.comment(
                "Wooded Badlands grows bent small dark oak trees instead of vanilla oak trees.")
                .define("small_dark_oaks_spawn", true);

            builder.pop();
            
            builder.comment("Values for biome frequencies; lower = more rare. (Requires restart)")
                .push("biome_weights");
            
            // TerraBlender 以 Region 为单位划分世界（vanilla_overworld_region_weight 默认 10）。
            // 该权重只决定「世界有多大比例的面积被划入本 Region」= weight / (weight + 10)，
            // 与「群系在同一 Region 内占多少面积」是两回事：后者取决于 Region 里 addBiomes()
            // 吐出的气候参数点覆盖范围（本模组只替换红树林沼泽等少数几格）。
            // 所以 10 的真实含义是「约一半区域分给本 Region」，而不是「bayou 与原版群系等频」。
            this.bayouWeight = builder.define("bayou_weight", 10);

            // Abundance（花田）Region 的权重。原独立模组的 biome_weight，合并后改名以便与
            // bayou_weight 区分（旧配置文件的 biome_weight 键将失效，改此项后重启生效）。
            this.abundanceWeight = builder.comment(
                "Abundance (flower fields) Region weight. Same dilution rule as bayou_weight: "
                + "share = weight / (weight + 10 + other regions).")
                .define("abundance_weight", 2);

            // Hanami（山樱森林）Region 的权重。合并后新增该 Region 会稀释各 Region 地盘：
            // vanilla10 + bayou10 + abundance2 共 22（bayou 45.5%），加 yamazakura10 后总 32
            // （bayou 31.25%）。这是用户已接受的行为，bayou_weight 保持 10 不动。
            this.yamazakuraWeight = builder.comment(
                "Hanami (yamazakura forest) Region weight. Adds a new region, diluting every "
                + "existing region's world share: vanilla10+bayou10+abundance2=22 (bayou 45.5%) "
                + "becomes 32 with yamazakura10 (bayou 31.25%). bayou_weight is intentionally "
                + "left at 10; the dilution is accepted. Requires restart.")
                .define("yamazakura_weight", 10);

            builder.pop();

            // ── 开花橡树（原 Fruitful，已并入）─────────────────────────────────
            builder.comment("Flowering oak tree biome selection (ported from Fruitful)").push("flowering_oaks");

            this.whitelist = builder.comment(
                "Whether flowerBiomes is a whitelist (true) or a blacklist (false).")
                .define("whitelist", true);
            this.flowerBiomes = builder.comment(
                "Biomes flowering oak trees can spawn in (whitelist) or are excluded from (blacklist). "
                + "flower_forest is always skipped by the config-driven modifier.")
                .defineListAllowEmpty("flowerBiomes", List.of(
                        "minecraft:forest",
                        "minecraft:windswept_forest",
                        "minecraft:flower_forest"
                ), o -> o instanceof String);

            builder.pop();

            // ── 蘑菇（原 Enhanced Mushrooms，已并入）──────────────────────────────
            // 键名沿用原模组（strippable_mushroom_blocks / food_obtainable），字段名沿用
            // EMConfig.Common（capsStrippable / foodObtainable），便于读取点逐行切换。
            builder.comment("Enhanced Mushrooms (merged) configuration").push("enhanced_mushrooms");

            this.capsStrippable = builder.comment(
                "Whether giant mushroom caps (red/brown/glow shroom) should be strippable with an axe")
                .define("strippable_mushroom_blocks", true);
            this.foodObtainable = builder.comment(
                "Whether the mod's food items are obtainable in survival")
                .define("food_obtainable", true);

            builder.pop();
            builder.pop();
        }
    }
    
    static {
        Pair<Common, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }

    /**
     * Looks up a boolean common config value by its JSON key for use in datapack conditions.
     * Key matches the config option name (e.g. "lily_flower_spawns").
     */
    public static boolean getBooleanConfig(String path) {
        return switch (path) {
            case "lily_flower_spawns" -> COMMON.doLiliesSpawn.get();
            case "small_dark_oaks_spawn" -> COMMON.doSmallDarkOaksSpawn.get();
            default -> true;
        };
    }
}
