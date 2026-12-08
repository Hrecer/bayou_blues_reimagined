package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** 骨架（H1）：独立物品注册器，内容在 H3 填充。 */
public class HanamiItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Hanami.MODID);
}
