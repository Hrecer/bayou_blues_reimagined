package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.common.entity.BlombEntity;
import com.teamaurora.hanami.common.entity.HanamiBoatEntity;
import com.teamaurora.hanami.common.entity.ThrownYamazakuraBlossomEntity;
import com.teamaurora.hanami.common.entity.YamazakuraBlossomEntity;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 实体类型。声明顺序照 1.16 {@code HanamiEntities} 字段顺序（船在 1.16 由 Blueprint 的
 * 共享实体承担，1.20.1 必须自持类型，故追加在末尾）。
 */
public class HanamiEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Hanami.MOD_ID);

    public static final RegistryObject<EntityType<YamazakuraBlossomEntity>> YAMAZAKURA_BLOSSOM = ENTITIES.register("yamazakura_blossom",
            () -> EntityType.Builder.<YamazakuraBlossomEntity>of(YamazakuraBlossomEntity::new, MobCategory.MISC)
                    .sized(1.0F, 0.1F)
                    .clientTrackingRange(64).updateInterval(3)
                    .build("bayou_blues:yamazakura_blossom"));

    public static final RegistryObject<EntityType<BlombEntity>> BLOMB = ENTITIES.register("blomb",
            () -> EntityType.Builder.<BlombEntity>of(BlombEntity::new, MobCategory.MISC)
                    .fireImmune().sized(0.98F, 0.98F).build("bayou_blues:blomb"));

    public static final RegistryObject<EntityType<ThrownYamazakuraBlossomEntity>> THROWN_YAMAZAKURA_BLOSSOM = ENTITIES.register("thrown_yamazakura_blossom",
            () -> EntityType.Builder.<ThrownYamazakuraBlossomEntity>of(ThrownYamazakuraBlossomEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(2)
                    .build("bayou_blues:thrown_yamazakura_blossom"));

    public static final RegistryObject<EntityType<HanamiBoatEntity>> YAMAZAKURA_BOAT = ENTITIES.register("yamazakura_boat",
            () -> EntityType.Builder.<HanamiBoatEntity>of(HanamiBoatEntity::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).clientTrackingRange(10)
                    .build("bayou_blues:yamazakura_boat"));
}
