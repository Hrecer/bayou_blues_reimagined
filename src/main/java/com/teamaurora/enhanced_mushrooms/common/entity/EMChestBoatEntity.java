package com.teamaurora.enhanced_mushrooms.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class EMChestBoatEntity extends ChestBoat {
    private final Supplier<Item> dropItem;
    private final Supplier<Item> plankItem;

    public EMChestBoatEntity(EntityType<? extends Boat> type, Level level, Supplier<Item> dropItem, Supplier<Item> plankItem) {
        super(type, level);
        this.dropItem = dropItem;
        this.plankItem = plankItem;
    }

    public EMChestBoatEntity(EntityType<? extends Boat> type, Level level, double x, double y, double z, Supplier<Item> dropItem, Supplier<Item> plankItem) {
        this(type, level, dropItem, plankItem);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return this.dropItem.get();
    }

    // 原版 checkFallDamage 按 Boat.Type 掉木板，自研船型的 variant 恒为橡木，这里换成本木种木板。
    @Override
    public ItemEntity spawnAtLocation(ItemLike item) {
        return item.asItem() == Items.OAK_PLANKS ? super.spawnAtLocation(this.plankItem.get()) : super.spawnAtLocation(item);
    }
}
