package com.teamaurora.hanami.common.entity;

import com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * 山樱船实体：继承公共木船逻辑，掉山樱船物品与山樱木板。
 */
public class HanamiBoatEntity extends FlowerBoatEntity {

    public HanamiBoatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public HanamiBoatEntity(EntityType<? extends Boat> type, Level level, double x, double y, double z) {
        super(type, level, x, y, z);
    }

    @Override
    public Item getDropItem() {
        return HanamiItems.YAMAZAKURA_BOAT.get();
    }

    @Override
    public ItemLike getPlank() {
        return HanamiBlocks.YAMAZAKURA_PLANKS.get();
    }
}
