package com.teamaurora.fruitful.core.other;

import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import com.teamaurora.fruitful.core.registry.FruitfulEffects;
import com.teamaurora.fruitful.core.registry.FruitfulItems;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 交易与进食事件。
 * <p>
 * 原 Fruitful 的 {@code AddReloadListenerEvent}（{@code FruitfulAdvancementModifiers}）已按合并
 * 决策删除：宿主 {@code BayouBluesEvents.onAddReloadListeners} 已注册同机制的双监听器 +
 * {@code AdvancementModifiers} 加载器，迁入会双注册、双应用。
 */
@Mod.EventBusSubscriber(modid = com.teamaurora.fruitful.core.Fruitful.MOD_ID)
public class FruitfulEvents {

    @SubscribeEvent
    public static void livingEntityUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        ItemStack item = event.getItem();
        LivingEntity entity = event.getEntity();
        MobEffect sustaining = FruitfulEffects.SUSTAINING.get();

        // SUSTAINING: while the effect is active, eating any edible food restores extra hunger.
        MobEffectInstance current = entity.getEffect(sustaining);
        if (current != null && item.isEdible() && entity instanceof Player player) {
            int foodToAdd = 2 * (current.getAmplifier() + 1);
            int newFood = Math.min(20, player.getFoodData().getFoodLevel() + foodToAdd);
            player.getFoodData().setFoodLevel(newFood);
        }

        // APPLES (and tagged foods) grant Sustaining. Amplifier and minimum duration vary per tag;
        // an existing effect's remaining duration is preserved if it is already longer.
        if (item.is(FruitfulTags.Items.GIVES_SUSTAINING)) {
            grantSustaining(entity, sustaining, 200, 0);
        }
        if (item.is(FruitfulTags.Items.GIVES_SUSTAINING_II)) {
            grantSustaining(entity, sustaining, 200, 1);
        }
        if (item.is(FruitfulTags.Items.GIVES_SUSTAINING_LONG)) {
            grantSustaining(entity, sustaining, 400, 0);
        }
    }

    private static void grantSustaining(LivingEntity entity, MobEffect effect, int minDuration, int amplifier) {
        MobEffectInstance current = entity.getEffect(effect);
        int duration = minDuration;
        if (current != null) {
            duration = Math.max(minDuration, current.getDuration());
        }
        entity.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().add(new BasicItemListing(
                5,
                new ItemStack(FruitfulBlocks.FLOWERING_OAK_SAPLING.get().asItem()),
                8,
                1,
                0.15F));
        event.getGenericTrades().add(new BasicItemListing(
                4,
                new ItemStack(FruitfulItems.BAKED_APPLE.get()),
                4,
                2,
                0.15F));
    }
}
