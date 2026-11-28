package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.world.gen.feature.CoffeeWaterfrontFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.JacarandaFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.LavenderFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.MarigoldFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.NemophilaFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.RedbudFeature;
import com.teamaurora.bayou_blues.common.world.gen.feature.TropicalVegetationFeature;
import com.teamaurora.bayou_blues.common.world.gen.treedecorator.LeaveThunbergiaVineDecorator;
import com.teamaurora.bayou_blues.common.world.gen.treedecorator.TrunkThunbergiaVineDecorator;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Feature 类型注册表（5 个）+ 树装饰器类型（2 个）+ 树苗使用的 Configured 资源键。
 *
 * <p>萨瓜罗属 Better Badlands，TMP 不移植。
 * Configured/Placed Feature 的内容全部走 datapack JSON（P9.3），这里只注册"特征类型"本身，
 * 以及树苗（TreeGrower）引用的 {@link Configured} 资源键。
 *
 * <p>两个树装饰器从 1.18 提交 {@code d51e919} 删除前的版本恢复，供通贝里丛林树使用。
 */
public class FlowerFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, BayouBlues.MOD_ID);

    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_TYPES =
            DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, BayouBlues.MOD_ID);

    public static final RegistryObject<Feature<TreeConfiguration>> JACARANDA_TREE =
            FEATURES.register("jacaranda_tree", () -> new JacarandaFeature(TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<TreeConfiguration>> REDBUD_TREE =
            FEATURES.register("redbud_tree", () -> new RedbudFeature(TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> LAVENDER =
            FEATURES.register("lavender", () -> new LavenderFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MARIGOLD =
            FEATURES.register("marigold", () -> new MarigoldFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> NEMOPHILA =
            FEATURES.register("nemophila", () -> new NemophilaFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TROPICAL_VEGETATION =
            FEATURES.register("tropical_vegetation", () -> new TropicalVegetationFeature(NoneFeatureConfiguration.CODEC));

    /** 咖啡子系统：河岸湿润耕地上生成成熟咖啡灌木。 */
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> COFFEE_WATERFRONT =
            FEATURES.register("coffee_waterfront", () -> new CoffeeWaterfrontFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<TreeDecoratorType<?>> TRUNK_THUNBERGIA_VINE =
            TREE_DECORATOR_TYPES.register("trunk_thunbergia_vine",
                    () -> new TreeDecoratorType<>(TrunkThunbergiaVineDecorator.CODEC));
    public static final RegistryObject<TreeDecoratorType<?>> LEAVE_THUNBERGIA_VINE =
            TREE_DECORATOR_TYPES.register("leave_thunbergia_vine",
                    () -> new TreeDecoratorType<>(LeaveThunbergiaVineDecorator.CODEC));

    /**
     * 树苗（{@link com.teamaurora.bayou_blues.common.block.trees.*}）返回的 Configured 资源键。
     * 对应的 JSON 在 P9.3 / P11.7 落地。
     */
    public static final class Configured {
        public static final ResourceKey<ConfiguredFeature<?, ?>> JACARANDA =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("jacaranda"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_JACARANDA =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_jacaranda"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> JACARANDA_BEES_005 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("jacaranda_bees_005"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_JACARANDA_BEES_005 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_jacaranda_bees_005"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> REDBUD =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("redbud"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_REDBUD =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_redbud"));

        // ── 蓝花楹变种（P11）──
        public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_JACARANDA =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("blue_jacaranda"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_BLUE_JACARANDA =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_blue_jacaranda"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_JACARANDA_BEES_005 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("blue_jacaranda_bees_005"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_BLUE_JACARANDA_BEES_005 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_blue_jacaranda_bees_005"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_JACARANDA_BEES_0002 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("blue_jacaranda_bees_0002"));
        public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_BLUE_JACARANDA_BEES_0002 =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("flowering_blue_jacaranda_bees_0002"));

        // ── 通贝里丛林树（P11.14）──
        public static final ResourceKey<ConfiguredFeature<?, ?>> THUNBERGIA_JUNGLE =
                ResourceKey.create(Registries.CONFIGURED_FEATURE, BayouBlues.location("thunbergia_jungle"));
    }
}
