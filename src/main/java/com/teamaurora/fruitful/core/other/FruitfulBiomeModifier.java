package com.teamaurora.fruitful.core.other;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeGenerationSettingsBuilder;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

/**
 * Adds the given placed features to biomes selected by the whitelist/blacklist config
 * ({@code whitelist} / {@code flowerBiomes}, now living in {@link BayouBluesConfig}).
 * This is the one behaviour a static {@code forge:add_features} JSON cannot express, because the
 * blacklist mode means "every biome except those listed". The flower-forest tree replacement is
 * handled separately by stock {@code forge:remove_features}/{@code forge:add_features} JSON that
 * reference only {@code minecraft:trees_flower_forest}, so other mods' trees are never touched.
 */
public class FruitfulBiomeModifier implements BiomeModifier {
    public static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Fruitful.MOD_ID);

    public static final Codec<FruitfulBiomeModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(FruitfulBiomeModifier::features)
    ).apply(instance, FruitfulBiomeModifier::new));

    static {
        SERIALIZERS.register("fruitful_biome_modifier", () -> CODEC);
    }

    private final HolderSet<PlacedFeature> features;

    public FruitfulBiomeModifier(HolderSet<PlacedFeature> features) {
        this.features = features;
    }

    public HolderSet<PlacedFeature> features() {
        return this.features;
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        Optional<ResourceKey<Biome>> biomeKey = biome.unwrapKey();
        if (biomeKey.isPresent() && shouldGrowIn(biomeKey.get())) {
            BiomeGenerationSettingsBuilder generation = builder.getGenerationSettings();
            this.features.forEach(feature -> generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature));
        }
    }

    private static boolean shouldGrowIn(ResourceKey<Biome> biomeKey) {
        // The flower forest gets its rare flowering oaks from stock forge:add_features
        // (flowering_oak_infrequent_005) plus the forest_flower_trees replacement, so this
        // config-driven modifier always skips it to avoid stacking 15% on top of 5%.
        if (biomeKey.location().equals(Biomes.FLOWER_FOREST.location())) {
            return false;
        }
        boolean inList = BayouBluesConfig.COMMON.flowerBiomes.get().contains(biomeKey.location().toString());
        // whitelist=true: only listed biomes; whitelist=false: listed biomes are excluded.
        return BayouBluesConfig.COMMON.whitelist.get() == inList;
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
