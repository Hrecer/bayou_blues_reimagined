package com.teamaurora.hanami.common.data;

import com.teamaurora.hanami.common.entity.ThrownYamazakuraBlossomEntity;
import com.teamaurora.hanami.common.item.YamazakuraFlowerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * 发射器发射山樱花：shoot(方向, dy+0.1, 1.1, 6.0)，消耗 1 个。
 */
public class YamazakuraBlossomDispenseBehavior extends OptionalDispenseItemBehavior {

    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        this.setSuccess(false);
        Item item = stack.getItem();

        if (item instanceof YamazakuraFlowerItem) {
            Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
            Level level = source.getLevel();
            BlockPos pos = source.getPos().relative(direction);

            if (!level.isClientSide) {
                ThrownYamazakuraBlossomEntity blossom = new ThrownYamazakuraBlossomEntity(level,
                        pos.getX(), pos.getY(), pos.getZ());
                blossom.setItem(stack);
                blossom.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
                level.addFreshEntity(blossom);
            }
            stack.shrink(1);
            this.setSuccess(true);
        }
        return stack;
    }
}
