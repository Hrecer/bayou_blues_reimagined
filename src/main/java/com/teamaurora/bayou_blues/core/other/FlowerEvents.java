package com.teamaurora.bayou_blues.core.other;

import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerFeatures;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraftforge.event.level.SaplingGrowTreeEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * 交易注册。移植自 1.16.5 {@code FlowerEvents}：
 * <ul>
 *   <li>流浪商人（generic）：8 种花 1 绿宝石 / 个（max 12, xp 1）；3 种树苗 5 绿宝石 / 个（max 8, xp 1）；</li>
 *   <li>农民 1 级：20 薰衣草 → 1 绿宝石（max 16, xp 2, 价格倍率 0.05）。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = BayouBlues.MOD_ID)
public class FlowerEvents {

    private static Block block(String name) {
        return FlowerBlocks.get(name).get();
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> generic = event.getGenericTrades();

        // 8 种花：1 绿宝石 → 1 个
        for (String flower : new String[]{
                "sunny_marigold", "shady_marigold", "tall_marigold", "nemophila",
                "chicory", "amaranthus", "yellow_african_daisy", "purple_african_daisy"}) {
            Block b = block(flower);
            generic.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(b.asItem(), 1),
                    12, 1, 0.05F));
        }

        // 3 种树苗：5 绿宝石 → 1 个
        for (String sapling : new String[]{
                "jacaranda_sapling", "redbud_sapling", "flowering_redbud_sapling"}) {
            Block b = block(sapling);
            generic.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 5),
                    new ItemStack(b.asItem(), 1),
                    8, 1, 0.05F));
        }

        // ── P11 兜底交易：蓝花楹变种树苗（与 3 种树苗同参数）──────────────
        Block blueSapling = block("blue_jacaranda_sapling");
        generic.add((trader, rand) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 5),
                new ItemStack(blueSapling.asItem(), 1),
                8, 1, 0.05F));

        // ── P11 兜底交易：粉雏菊（与 8 种花同参数，只放一种做样品）────────
        Block pinkDaisy = block("pink_daisy");
        generic.add((trader, rand) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(pinkDaisy.asItem(), 1),
                12, 1, 0.05F));

        // ── 咖啡子系统兜底：野外丛林难找时的第二条获取途径 ────────────────
        // 1 绿宝石 → 1 咖啡种子，与现有 8 种花同参数（12 次、经验 1、涨价 0.05）。
        generic.add((trader, rand) -> new MerchantOffer(
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(FlowerItems.COFFEE_SEEDS.get(), 1),
                12, 1, 0.05F));
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.FARMER) {
            List<VillagerTrades.ItemListing> level1 = event.getTrades().get(1);
            level1.add((trader, rand) -> new MerchantOffer(
                    new ItemStack(FlowerItems.LAVENDER.get(), 20),
                    new ItemStack(Items.EMERALD, 1),
                    16, 2, 0.05F));
        }
    }

    /** 原版丛林树苗长成通贝里变种的概率。 */
    private static final float JUNGLE_VARIANT_CHANCE = 0.04F;

    /**
     * 原版丛林树苗有 {@value #JUNGLE_VARIANT_CHANCE} 概率长成通贝里丛林树。
     *
     * <p>判据只能用 {@link SaplingGrowTreeEvent#getFeature()} 的键：1×1 走
     * {@code JungleTreeGrower#getConfiguredFeature} 返回 {@code jungle_tree_no_vine}；
     * 2×2 走 {@code AbstractMegaTreeGrower#placeMega} 返回 {@code mega_jungle_tree}。
     * 后者刻意不替换——玩家摆 2×2 是明确要巨型树，换成普通尺寸属于功能回退。
     */
    @SubscribeEvent
    public static void onSaplingGrow(SaplingGrowTreeEvent event) {
        Holder<ConfiguredFeature<?, ?>> feature = event.getFeature();
        if (feature == null) {
            return;
        }
        ResourceKey<ConfiguredFeature<?, ?>> key = feature.unwrapKey().orElse(null);
        if (!TreeFeatures.JUNGLE_TREE_NO_VINE.equals(key)) {
            return;
        }
        if (event.getRandomSource().nextFloat() >= JUNGLE_VARIANT_CHANCE) {
            return;
        }
        event.setFeature(FlowerFeatures.Configured.THUNBERGIA_JUNGLE);
    }
}
