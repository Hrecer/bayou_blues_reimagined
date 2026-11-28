package com.teamaurora.bayou_blues.common.entity;

import com.teamaurora.bayou_blues.core.registry.FlowerEntities;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 木材船实体：行为与原版船一致，区别是掉落自己的船物品。
 */
public class FlowerBoatEntity extends Boat {

    public FlowerBoatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public FlowerBoatEntity(EntityType<? extends Boat> type, Level level, double x, double y, double z) {
        this(type, level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return this.getType() == FlowerEntities.REDBUD_BOAT.get()
                ? FlowerItems.REDBUD_BOAT.get()
                : FlowerItems.JACARANDA_BOAT.get();
    }
}
