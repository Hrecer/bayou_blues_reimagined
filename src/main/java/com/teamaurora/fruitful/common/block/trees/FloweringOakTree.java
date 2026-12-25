package com.teamaurora.fruitful.common.block.trees;

import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

public class FloweringOakTree extends AbstractTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_OAK =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_oak"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_FANCY_OAK =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_fancy_oak"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_OAK_BEES_005 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_oak_bees_005"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_FANCY_OAK_BEES_005 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_fancy_oak_bees_005"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_OAK_BEES_010 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_oak_bees_010"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_FANCY_OAK_BEES_010 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_fancy_oak_bees_010"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_OAK_BEES_025 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_oak_bees_025"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERING_FANCY_OAK_BEES_025 =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, Fruitful.location("flowering_fancy_oak_bees_025"));

    @Nullable
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
        // 1/10 chance for a fancy (large) oak. Saplings grown amidst flowers get a 25% beehive
        // chance (10% without flowers), routed through the configured bee variants. The _005 keys
        // stay for the flower-forest worldgen selectors.
        if (random.nextInt(10) == 0) {
            return hasFlowers ? FLOWERING_FANCY_OAK_BEES_025 : FLOWERING_FANCY_OAK_BEES_010;
        } else {
            return hasFlowers ? FLOWERING_OAK_BEES_025 : FLOWERING_OAK_BEES_010;
        }
    }
}
