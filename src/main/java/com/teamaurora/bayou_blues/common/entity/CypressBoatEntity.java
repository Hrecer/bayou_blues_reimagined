package com.teamaurora.bayou_blues.common.entity;

import com.teamaurora.bayou_blues.core.registry.BayouBluesBlocks;
import com.teamaurora.bayou_blues.core.registry.BayouBluesItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * 丝柏船实体：继承公共木船逻辑，掉丝柏船物品与丝柏木板。
 */
public class CypressBoatEntity extends FlowerBoatEntity {

    public CypressBoatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public CypressBoatEntity(EntityType<? extends Boat> type, Level level, double x, double y, double z) {
        super(type, level, x, y, z);
    }

    @Override
    public Item getDropItem() {
        return BayouBluesItems.CYPRESS_BOAT.get();
    }

    @Override
    public ItemLike getPlank() {
        return BayouBluesBlocks.CYPRESS_PLANKS.get();
    }
}
