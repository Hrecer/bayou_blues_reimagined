package com.teamaurora.enhanced_mushrooms.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface BoatFactory<T extends Boat> {
    T create(EntityType<T> type, Level level, double x, double y, double z);
}
