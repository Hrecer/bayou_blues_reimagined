package com.teamaurora.bayou_blues.core.other;

import com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

/**
 * 船发射器行为，对齐原版 {@link net.minecraft.core.dispenser.BoatDispenseItemBehavior}。
 */
public class FlowerBoatDispenseBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultBehavior = new DefaultDispenseItemBehavior();
    private final Supplier<EntityType<FlowerBoatEntity>> boatType;

    public FlowerBoatDispenseBehavior(Supplier<EntityType<FlowerBoatEntity>> boatType) {
        this.boatType = boatType;
    }

    @Override
    @Nonnull
    public ItemStack execute(BlockSource source, @Nonnull ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Level level = source.getLevel();
        double offset = 0.5625D + (double) this.boatType.get().getWidth() / 2.0D;
        double x = source.x() + (double) direction.getStepX() * offset;
        double y = source.y() + (double) ((float) direction.getStepY() * 1.125F);
        double z = source.z() + (double) direction.getStepZ() * offset;
        BlockPos blockPos = source.getPos().relative(direction);
        double yOffset;
        if (level.getFluidState(blockPos).is(FluidTags.WATER)) {
            yOffset = 1.0D;
        } else {
            if (!level.getBlockState(blockPos).isAir() || !level.getFluidState(blockPos.below()).is(FluidTags.WATER)) {
                return this.defaultBehavior.dispense(source, stack);
            }
            yOffset = 0.0D;
        }

        FlowerBoatEntity boat = new FlowerBoatEntity(this.boatType.get(), level, x, y + yOffset, z);
        boat.setYRot(direction.toYRot());
        level.addFreshEntity(boat);
        stack.shrink(1);
        return stack;
    }
}
