package com.teamaurora.hanami.common.world.gen.placement;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.registries.DeferredRegister;

/** 骨架（H1）：4 个自研 PlacementModifierType 注册器，内容在 H6 填充。 */
public class HanamiPlacementModifiers {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER_TYPES =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Hanami.MODID);
}
