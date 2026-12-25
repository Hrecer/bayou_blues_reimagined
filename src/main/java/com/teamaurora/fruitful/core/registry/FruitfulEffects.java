package com.teamaurora.fruitful.core.registry;

import com.teamaurora.fruitful.common.potion.SustainingEffect;
import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FruitfulEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Fruitful.MOD_ID);

    public static final RegistryObject<MobEffect> SUSTAINING = EFFECTS.register("sustaining", SustainingEffect::new);
}
