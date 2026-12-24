package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.enhanced_mushrooms.common.entity.EMBoatEntity;
import com.teamaurora.enhanced_mushrooms.common.entity.EMChestBoatEntity;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EMEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, EnhancedMushrooms.MOD_ID);

    private static <T extends net.minecraft.world.entity.vehicle.Boat> RegistryObject<EntityType<T>> boat(
            String name, EntityType.EntityFactory<T> factory) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(1.375F, 0.5625F).clientTrackingRange(10).build(name));
    }

    public static final RegistryObject<EntityType<EMBoatEntity>> MUSHROOM_BOAT = boat("mushroom_boat",
            (type, level) -> new EMBoatEntity(type, level, () -> EMItems.MUSHROOM_BOAT.getFirst().get(), () -> EMBlocks.MUSHROOM_PLANKS.get().asItem()));
    public static final RegistryObject<EntityType<EMChestBoatEntity>> MUSHROOM_CHEST_BOAT = boat("mushroom_chest_boat",
            (type, level) -> new EMChestBoatEntity(type, level, () -> EMItems.MUSHROOM_BOAT.getSecond().get(), () -> EMBlocks.MUSHROOM_PLANKS.get().asItem()));
    public static final RegistryObject<EntityType<EMBoatEntity>> BROWN_MUSHROOM_BOAT = boat("brown_mushroom_boat",
            (type, level) -> new EMBoatEntity(type, level, () -> EMItems.BROWN_MUSHROOM_BOAT.get(), () -> EMBlocks.BROWN_MUSHROOM_PLANKS.get().asItem()));
    public static final RegistryObject<EntityType<EMBoatEntity>> GLOWSHROOM_BOAT = boat("glow_shroom_boat",
            (type, level) -> new EMBoatEntity(type, level, () -> EMItems.GLOWSHROOM_BOAT.get(), () -> EMBlocks.GLOWSHROOM_PLANKS.get().asItem()));
}
