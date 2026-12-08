package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;

/** 骨架（H1）：Feature 注册器，内容在 H3 填充。 */
public class HanamiFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Hanami.MODID);
}
