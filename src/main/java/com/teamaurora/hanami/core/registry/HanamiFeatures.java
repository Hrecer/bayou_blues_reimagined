package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.common.world.gen.feature.FallenYamazakuraLeavesFeature;
import com.teamaurora.hanami.common.world.gen.feature.HanamiRandomPatchFeature;
import com.teamaurora.hanami.common.world.gen.feature.KoiPondFeature;
import com.teamaurora.hanami.common.world.gen.feature.ShortBambooFeature;
import com.teamaurora.hanami.common.world.gen.feature.YamazakuraTreeFeature;
import com.teamaurora.hanami.common.world.gen.feature.YamazakuraTreeWithFallenLeavesFeature;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class HanamiFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Hanami.MOD_ID);

    public static final RegistryObject<Feature<TreeConfiguration>> YAMAZAKURA_TREE =
            FEATURES.register("yamazakura_tree", () -> new YamazakuraTreeFeature(TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<TreeConfiguration>> YAMAZAKURA_TREE_WITH_FALLEN_LEAVES =
            FEATURES.register("yamazakura_tree_with_fallen_leaves", () -> new YamazakuraTreeWithFallenLeavesFeature(TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SHORT_BAMBOO =
            FEATURES.register("short_bamboo", () -> new ShortBambooFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FALLEN_YAMAZAKURA_LEAVES =
            FEATURES.register("fallen_yamazakura_leaves", () -> new FallenYamazakuraLeavesFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> KOI_POND =
            FEATURES.register("koi_pond", () -> new KoiPondFeature(NoneFeatureConfiguration.CODEC));

    /** 1.16 语义的 random_patch（整片只采样一次状态），用于郁金香花丛的权重混色。 */
    public static final RegistryObject<Feature<HanamiRandomPatchFeature.PatchConfiguration>> SINGLE_STATE_PATCH =
            FEATURES.register("single_state_patch", () -> new HanamiRandomPatchFeature(HanamiRandomPatchFeature.PatchConfiguration.CODEC));
}
