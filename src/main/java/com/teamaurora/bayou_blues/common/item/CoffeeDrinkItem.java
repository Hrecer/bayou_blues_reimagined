package com.teamaurora.bayou_blues.common.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

/**
 * 咖啡系饮品。结构与 {@link LavenderTeaItem} 一致（{@code DRINK} 动画 + 返还玻璃瓶），
 * 差别只是支持<b>同时施加多个效果</b>——菊苣咖啡就有速度/抗性/生命恢复三重效果。
 *
 * <p>所有效果参数统一为 amplifier 0（"温和但持久"），靠效果数量与时长区分强度档次，
 * 不去碾压原版药水。
 */
public class CoffeeDrinkItem extends Item {

    /** 单个效果：类型 + 持续 tick + 放大器。 */
    public record EffectSpec(Supplier<MobEffect> effect, int duration, int amplifier) {}

    private final List<EffectSpec> effects;

    public CoffeeDrinkItem(Properties properties, EffectSpec... effects) {
        super(properties);
        this.effects = List.of(effects);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        super.finishUsingItem(stack, level, entity);

        if (entity instanceof Player player) {
            for (EffectSpec spec : this.effects) {
                player.addEffect(new MobEffectInstance(spec.effect().get(), spec.duration(),
                        spec.amplifier(), false, true, true));
            }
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