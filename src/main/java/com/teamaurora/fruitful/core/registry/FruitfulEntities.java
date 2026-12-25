package com.teamaurora.fruitful.core.registry;

import com.teamaurora.fruitful.common.entity.FallingAppleEntity;
import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class FruitfulEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Fruitful.MOD_ID);

    public static final RegistryObject<EntityType<FallingAppleEntity>> FALLING_APPLE = ENTITIES.register("falling_apple",
            () -> EntityType.Builder.<FallingAppleEntity>of(FallingAppleEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("bayou_blues:falling_apple"));
}
