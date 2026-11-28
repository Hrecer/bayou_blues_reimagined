package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity;
import com.teamaurora.bayou_blues.common.entity.living.Screecher;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FlowerEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BayouBlues.MOD_ID);

    public static final RegistryObject<EntityType<FlowerBoatEntity>> JACARANDA_BOAT = ENTITIES.register("jacaranda_boat",
            () -> EntityType.Builder.<FlowerBoatEntity>of(FlowerBoatEntity::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).clientTrackingRange(10).build("jacaranda_boat"));

    public static final RegistryObject<EntityType<FlowerBoatEntity>> REDBUD_BOAT = ENTITIES.register("redbud_boat",
            () -> EntityType.Builder.<FlowerBoatEntity>of(FlowerBoatEntity::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).clientTrackingRange(10).build("redbud_boat"));

    /** 尖啸者：敌对生物，1.1×1.0 碰撞箱，客户端追踪 64。 */
    public static final RegistryObject<EntityType<Screecher>> SCREECHER = ENTITIES.register("screecher",
            () -> EntityType.Builder.<Screecher>of(Screecher::new, MobCategory.MONSTER)
                    .sized(1.1F, 1.0F).clientTrackingRange(64).build("screecher"));
}
