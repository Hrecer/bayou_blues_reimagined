package com.teamaurora.hanami.core.other;

import com.teamaurora.hanami.common.entity.YamazakuraBlossomEntity;
import com.teamaurora.hanami.core.Hanami;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 三个效果的实际作用（效果本体是空壳，行为全在事件里，照 1.16 {@code HanamiEvents}）：
 * instability 放大击退；nourishing 额外回饥饿；unsalutary 额外扣饥饿。
 */
@Mod.EventBusSubscriber(modid = Hanami.MODID)
public final class HanamiEvents {

    private HanamiEvents() {}

    @SubscribeEvent
    public static void livingKnockBack(LivingKnockBackEvent event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance instability = entity.getEffect(HanamiEffects.INSTABILITY.get());
        if (instability != null) {
            int amplifier = instability.getAmplifier();
            event.setStrength(event.getStrength() * (2 + amplifier));
        }
    }

    @SubscribeEvent
    public static void livingEntityUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        ItemStack item = event.getItem();
        LivingEntity entity = event.getEntity();

        MobEffectInstance nourishing = entity.getEffect(HanamiEffects.NOURISHING.get());
        if (nourishing != null && item.isEdible()) {
            int foodToAdd = 2 * (nourishing.getAmplifier() + 1);
            if (entity instanceof Player player) {
                player.getFoodData().eat(foodToAdd, 0);
            }
        }

        MobEffectInstance unsalutary = entity.getEffect(HanamiEffects.UNSALUTARY.get());
        if (unsalutary != null && item.isEdible()) {
            FoodProperties food = item.getItem().getFoodProperties();
            if (food != null) {
                int foodToRemove = Math.min(2 * (unsalutary.getAmplifier() + 1), food.getNutrition());
                if (entity instanceof Player player) {
                    foodToRemove = Math.min(foodToRemove, player.getFoodData().getFoodLevel());
                    player.getFoodData().eat(-foodToRemove, 0);
                }
            }
        }
    }

    /**
     * 山樱叶下方自然飘落野生花瓣（§3.13）：仅 Phase.END，基础 0.001，
     * 雨天 +0.001、满月 +0.002；21³ 内每片满足条件的叶子再 1/40 概率生成，仅服务端。
     */
    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        Level level = player.level();
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        float spawnChance = 0.0010F;
        float modifiedSpawnChance = spawnChance;
        if (level.isRaining() || level.isThundering()) modifiedSpawnChance += spawnChance;
        if (level.getMoonBrightness() == 1.0F) modifiedSpawnChance += 2 * spawnChance;
        if (level.random.nextFloat() >= modifiedSpawnChance) return;

        BlockPos playerBlockPos = BlockPos.containing(player.position());
        for (BlockPos pos : BlockPos.betweenClosed(playerBlockPos.offset(-10, -10, -10), playerBlockPos.offset(10, 10, 10))) {
            if (pos.getY() <= 1 || pos.getY() >= level.getHeight()) continue;
            var state = level.getBlockState(pos);
            if (!state.is(HanamiBlocks.YAMAZAKURA_LEAVES.get()) || state.getValue(LeavesBlock.PERSISTENT)) continue;
            if (!level.getBlockState(pos.below()).isAir() || !level.getBlockState(pos.below().north()).isAir()) continue;
            if (level.random.nextInt(40) != 0) continue;

            YamazakuraBlossomEntity blossom = new YamazakuraBlossomEntity(level,
                    pos.getX() + 0.5D, pos.getY() - 1, pos.getZ() + 0.5D, true);
            level.addFreshEntity(blossom);
        }
    }
}
