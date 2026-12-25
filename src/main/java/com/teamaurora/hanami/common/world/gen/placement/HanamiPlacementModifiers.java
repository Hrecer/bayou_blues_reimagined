package com.teamaurora.hanami.common.world.gen.placement;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 4 个自研 PlacementModifier 的类型注册（方案 §3.3.2）。
 * 必须挂 mod 总线并在世界加载前完成注册，否则 placed_feature JSON 里
 * {@code "type":"hanami:..."} 解析失败。
 */
public class HanamiPlacementModifiers {

    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Hanami.MOD_ID);

    public static final RegistryObject<PlacementModifierType<HeightmapSpreadDoublePlacement>> HEIGHTMAP_SPREAD_DOUBLE =
            register("heightmap_spread_double", HeightmapSpreadDoublePlacement.CODEC);
    public static final RegistryObject<PlacementModifierType<CountExtraPlacement>> COUNT_EXTRA =
            register("count_extra", CountExtraPlacement.CODEC);
    public static final RegistryObject<PlacementModifierType<Spread32AbovePlacement>> SPREAD_32_ABOVE =
            register("spread_32_above", Spread32AbovePlacement.CODEC);
    public static final RegistryObject<PlacementModifierType<CountFeatureSpreadPlacement>> COUNT_FEATURE_SPREAD =
            register("count_feature_spread", CountFeatureSpreadPlacement.CODEC);

    private static <P extends PlacementModifier> RegistryObject<PlacementModifierType<P>> register(
            String name, com.mojang.serialization.Codec<P> codec) {
        return PLACEMENT_MODIFIER_TYPES.register(name, () -> () -> codec);
    }
}
