package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;

/** 骨架（H1）：粒子类型注册器，内容在 H3 填充。 */
public class HanamiParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, Hanami.MODID);
}
