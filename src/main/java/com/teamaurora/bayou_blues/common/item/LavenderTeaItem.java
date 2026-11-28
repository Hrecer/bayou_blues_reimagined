package com.teamaurora.bayou_blues.common.item;

import com.teamaurora.bayou_blues.core.registry.FlowerEffects;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 薰衣草茶：饮用后获得 200 tick "支援"效果，并返还玻璃瓶。
 * 效果参数与上游一致：amplifier 0、非环境、可见、显示图标。
 */
public class LavenderTeaItem extends Item {
    public LavenderTeaItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // super 走 LivingEntity.eat，已内含 CONSUME_ITEM 触发与使用统计
        super.finishUsingItem(stack, level, entity);

        if (entity instanceof Player player) {
            player.addEffect(new MobEffectInstance(FlowerEffects.SUPPORTIVE.get(), 200, 0, false, true, true));
        }

        ItemStack result = new ItemStack(Items.GLASS_BOTTLE);
        if (stack.isEmpty()) {
            return result;
        }
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            if (!player.getInventory().add(result)) {
                player.drop(result, false);
            }
        }
        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }
}
