package com.teamaurora.bayou_blues.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;

/**
 * 船实体工厂：让 {@code FlowerBoatItem}/{@code FlowerBoatRenderer}/{@code FlowerBoatDispenseBehavior}
 * 泛型化后可为不同船种（jacaranda/redbud/yamazakura…）复用，而不写死具体实体类。
 */
@FunctionalInterface
public interface BoatFactory<T extends Boat> {
    T create(EntityType<T> type, Level level, double x, double y, double z);
}
