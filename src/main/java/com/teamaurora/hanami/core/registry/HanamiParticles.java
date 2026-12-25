package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 两个粒子类型（alwaysShow=true）。声明顺序与 1.16 一致：blossom_petal 在前、blossom 在后。
 * 客户端工厂注册见 {@code HanamiClientSetup#registerParticleProviders}。
 */
public class HanamiParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, Hanami.MOD_ID);

    public static final RegistryObject<SimpleParticleType> BLOSSOM_PETAL = PARTICLES.register("blossom_petal",
            () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> BLOSSOM = PARTICLES.register("blossom",
            () -> new SimpleParticleType(true));
}
