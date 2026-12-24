package com.teamaurora.enhanced_mushrooms.core.other;

import com.teamaurora.enhanced_mushrooms.common.entity.BoatFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

public class EMBoatDispenseBehavior<T extends Boat> extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultBehavior = new DefaultDispenseItemBehavior();
    private final Supplier<EntityType<T>> boatType;
    private final BoatFactory<T> factory;

    public EMBoatDispenseBehavior(Supplier<EntityType<T>> boatType, BoatFactory<T> factory) {
        this.boatType = boatType;
        this.factory = factory;
    }

    @Override
    @Nonnull
    public ItemStack execute(BlockSource source, @Nonnull ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Level level = source.getLevel();
        double offset = 0.5625D + (double) this.boatType.get().getWidth() / 2.0D;
        double x = source.x() + direction.getStepX() * offset;
        double y = source.y() + direction.getStepY() * 1.125F;
        double z = source.z() + direction.getStepZ() * offset;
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
        T boat = this.factory.create(this.boatType.get(), level, x, y + yOffset, z);
        boat.setYRot(direction.toYRot());
        if (!level.isClientSide) {
            level.addFreshEntity(boat);
        }
        stack.shrink(1);
        return stack;
    }
}
