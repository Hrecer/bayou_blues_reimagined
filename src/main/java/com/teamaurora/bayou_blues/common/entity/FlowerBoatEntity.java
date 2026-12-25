package com.teamaurora.bayou_blues.common.entity;

import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerEntities;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 木船实体公共基类：行为与原版船一致，区别是掉落自己的船物品，
 * 且摔碎时按木板种类掉 3 块对应木板 + 2 根木棍（对齐 1.16 Blueprint 行为，
 * 避免原版默认按橡木船掉落橡木木板）。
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

    public ItemLike getPlank() {
        return this.getType() == FlowerEntities.REDBUD_BOAT.get()
                ? FlowerBlocks.get("redbud_planks").get()
                : FlowerBlocks.get("jacaranda_planks").get();
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        boolean waterLanding = this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER);
        if (!this.isPassenger() && onGround && this.fallDistance > 3.0F && !waterLanding) {
            this.causeFallDamage(this.fallDistance, 1.0F, this.damageSources().fall());
            if (!this.level().isClientSide && !this.isRemoved()) {
                this.kill();
                if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                    for (int i = 0; i < 3; ++i) {
                        this.spawnAtLocation(this.getPlank());
                    }
                    for (int i = 0; i < 2; ++i) {
                        this.spawnAtLocation(Items.STICK);
                    }
                }
            }
            this.resetFallDistance();
        }
        super.checkFallDamage(y, onGround, state, pos);
    }
}
