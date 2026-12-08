package com.teamaurora.hanami.common.entity;

import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 山樱船：行为与原版船一致；被毁/摔碎掉山樱船物品与山樱木板。
 */
public class HanamiBoatEntity extends Boat {

    public HanamiBoatEntity(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    public HanamiBoatEntity(EntityType<? extends Boat> type, Level level, double x, double y, double z) {
        this(type, level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return HanamiItems.YAMAZAKURA_BOAT.get();
    }

    /**
     * 摔碎时掉 3 个山樱木板 + 2 根木棍（1.16 Blueprint 行为）。
     * 原版会按 Boat.Type 掉橡木木板，这里改成山樱木板。
     */
    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        boolean waterLanding = this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER);
        if (!this.isPassenger() && onGround && this.fallDistance > 3.0F && !waterLanding) {
            this.causeFallDamage(this.fallDistance, 1.0F, this.damageSources().fall());
            if (!this.level().isClientSide && !this.isRemoved()) {
                this.kill();
                if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                    for (int i = 0; i < 3; ++i) {
                        this.spawnAtLocation(HanamiBlocks.YAMAZAKURA_PLANKS.get());
                    }
                    for (int i = 0; i < 2; ++i) {
                        this.spawnAtLocation(Items.STICK);
                    }
                }
            }
            this.resetFallDistance();
        }
        // 仍走原版路径更新内部 lastYd 等状态；fallDistance 已清零，不会二次掉落。
        super.checkFallDamage(y, onGround, state, pos);
    }
}
