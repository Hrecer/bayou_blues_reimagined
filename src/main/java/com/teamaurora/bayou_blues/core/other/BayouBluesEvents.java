package com.teamaurora.bayou_blues.core.other;

import com.teamaurora.bayou_blues.common.block.CypressKneeBlock;
import com.teamaurora.bayou_blues.common.block.DoubleCypressKneeBlock;
import com.teamaurora.bayou_blues.common.block.LilyFlowerBlock;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.bayou_blues.core.registry.BayouBluesBlocks;
import com.teamaurora.bayou_blues.core.registry.BayouBluesEffects;
import com.teamaurora.bayou_blues.core.registry.BayouBluesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = BayouBlues.MOD_ID)
public class BayouBluesEvents {

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        // Parse data/<ns>/advancement_modifiers/*.json first...
        event.addListener(new AdvancementModifiers());
        // ...then patch the already-built advancements once vanilla has loaded them, so the
        // patches apply on first world load (not only on /reload).
        var resources = event.getServerResources();
        event.addListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                manager -> AdvancementModifiers.applyToLoaded(resources));
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FALL)) {
            LivingEntity entity = event.getEntity();
            Level level = entity.level();
            BlockPos pos = entity.blockPosition();
            // 实体站在不满一格的膝根上时 blockPosition() 就是膝根那格；
            // 大膝根上/下半截的落脚格也可能落在下一格，两处都要检查。
            if (isCypressKnee(level.getBlockState(pos))
                    || isCypressKnee(level.getBlockState(pos.below()))) {
                event.setAmount(event.getAmount() * 2.0F);
            }
        }
    }

    private static boolean isCypressKnee(BlockState state) {
        Block block = state.getBlock();
        return block instanceof CypressKneeBlock || block instanceof DoubleCypressKneeBlock;
    }

    /**
     * 屈服（BBB 移植）：带屈服效果的生物受非魔法伤害时，被附加 5~N 秒剧毒
     * （100 + 25×等级 tick，隐藏粒子与图标）。对应 BBB 的 {@code onLivingEntityDamage}。
     */
    @SubscribeEvent
    public static void onLivingDamageSuccumbing(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance instance = entity.getEffect(BayouBluesEffects.SUCCUMBING.get());
        if (instance != null && !event.getSource().is(DamageTypes.MAGIC)) {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100 + 25 * instance.getAmplifier(), 0, false, false, false));
        }
    }

    private static boolean checkAdjacentForSolid(Level level, BlockPos pos) {
        for (int i = 0; i < 4; i++) {
            Direction dir = Direction.from2DDataValue(i);
            BlockPos poffset = pos.relative(dir);

            if (level.getFluidState(poffset).getType() != Fluids.WATER) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onBonemealUse(BonemealEvent event) {
        BlockState state = event.getBlock();
        BlockPos pos = event.getPos();
        Level level = event.getLevel();

        // Lily pad bonemeal behavior
        if (state.getBlock() == Blocks.LILY_PAD
                && BayouBluesConfig.COMMON.lilyBonemealBehavior.get() == 1) {

            if (ModList.get().isLoaded(CompatMods.ENVIRONMENTAL)
                    && !level.getRandom().nextBoolean()
                    && !checkAdjacentForSolid(level, pos.below())) {
                // 装了 Environmental 且为开阔水面时改长它的大睡莲
                if (!level.isClientSide) {
                    BayouBluesEnvironmentalCompat.tryGrowLargeLilyPad(level, pos);
                }
            } else {
                Block lily = LilyFlowerBlock.getRandomLily(level.getRandom());

                if (!level.isClientSide) {
                    level.setBlock(pos, lily.defaultBlockState(), 3);
                }
            }
            event.setResult(Event.Result.ALLOW);
        }

        // Lily flower bonemeal behavior (duplicate item)
        if (BayouBluesConfig.COMMON.lilyBonemealBehavior.get() == 2) {
            Block stateBlock = state.getBlock();
            if (stateBlock instanceof LilyFlowerBlock) {
                Block.popResource(level, pos, new ItemStack(stateBlock.asItem()));
                event.setResult(Event.Result.ALLOW);
            }
        }

        // Giant fern bonemeal
        if (state.getBlock() == Blocks.LARGE_FERN) {
            if (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                DoublePlantBlock.placeAt(level, BayouBluesBlocks.GIANT_FERN.get().defaultBlockState(), pos, 3);
            } else {
                DoublePlantBlock.placeAt(level, BayouBluesBlocks.GIANT_FERN.get().defaultBlockState(), pos.below(), 3);
            }
            event.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public static void onWandererTradesEvent(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> genericTrades = event.getGenericTrades();
        List<VillagerTrades.ItemListing> rareTrades = event.getRareTrades();

        // Generic trades
        genericTrades.add((trader, rand) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(BayouBluesBlocks.ALGAE.get().asItem(), 2),
                6, 1, 0.05F));
        
        genericTrades.add((trader, rand) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 5),
                new ItemStack(BayouBluesBlocks.CYPRESS_SAPLING.get().asItem(), 1),
                8, 1, 0.05F));

        // Rare trades - lilies
        if (BayouBluesConfig.COMMON.doLiliesSpawn.get() 
                || BayouBluesConfig.COMMON.lilyBonemealBehavior.get() != 0) {
            
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.BLUE_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.CYAN_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.LIGHT_BLUE_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.LIGHT_GRAY_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.WHITE_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.PINK_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.PURPLE_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
            rareTrades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesBlocks.MAGENTA_LILY.get().asItem(), 1),
                    7, 1, 0.05F));
        }
    }

    @SubscribeEvent
    public static void onVillagerTradesEvent(VillagerTradesEvent event) {
        if (event.getType().equals(VillagerProfession.FARMER)) {
            List<VillagerTrades.ItemListing> trades = event.getTrades().get(2);
            
            trades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesItems.GOOSEBERRY_PIE.get(), 4),
                    12, 5, 0.05F));
            
            trades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(BayouBluesItems.GOOSEBERRY_JAM_COOKIE.get(), 18),
                    12, 5, 0.05F));
            
            trades.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 2),
                    new ItemStack(BayouBluesItems.GOOSEBERRIES.get(), 16),
                    12, 10, 0.05F));
        }
    }
}
