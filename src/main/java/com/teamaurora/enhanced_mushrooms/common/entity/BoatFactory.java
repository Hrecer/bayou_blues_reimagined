package com.teamaurora.enhanced_mushrooms.common.entity;

import net.minecraft.world.entity.vehicle.Boat;

/** 与宿主 {@link com.teamaurora.bayou_blues.common.entity.BoatFactory} 完全一致，继承复用（D13，保留类名/包名/签名）。 */
@FunctionalInterface
public interface BoatFactory<T extends Boat> extends com.teamaurora.bayou_blues.common.entity.BoatFactory<T> {
}
