package com.teamaurora.hanami.core.other;

import com.teamaurora.hanami.core.Hanami;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.BasicItemListing;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * 4 条交易（方案 §4.2）。
 *
 * <p>1.16 用 Blueprint {@code TradeUtil.AbnormalsTrade}；1.20.1 用 Forge 公开的
 * {@link BasicItemListing}（构造参数与 1.16 {@code BasicTrade} 同序）。
 */
@Mod.EventBusSubscriber(modid = Hanami.MOD_ID)
public final class HanamiTrades {

    private HanamiTrades() {}

    /** 绿宝石 → 物品。 */
    public static VillagerTrades.ItemListing sellEmeralds(int emeraldCount, Item output, int outputCount, int maxTrades, int xp, float priceMult) {
        return new BasicItemListing(emeraldCount, new ItemStack(output, outputCount), maxTrades, xp, priceMult);
    }

    /** 物品 → 绿宝石。 */
    public static VillagerTrades.ItemListing sellToVillager(Item input, int inputCount, int emeraldCount, int maxTrades, int xp, float priceMult) {
        return new BasicItemListing(new ItemStack(input, inputCount), new ItemStack(Items.EMERALD, emeraldCount), maxTrades, xp, priceMult);
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        List<VillagerTrades.ItemListing> genericTrades = event.getGenericTrades();
        genericTrades.add(sellEmeralds(5, HanamiBlocks.YAMAZAKURA_SAPLING.get().asItem(), 1, 8, 1, 0.05F));
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.FARMER) {
            event.getTrades().get(2).add(sellEmeralds(1, HanamiItems.YAMAZAKURA_CHERRY_PIE.get(), 4, 12, 5, 0.05F));
            event.getTrades().get(4).add(sellEmeralds(2, HanamiItems.BLACK_FOREST_GATEAU.get(), 1, 12, 15, 0.05F));
        } else if (event.getType() == VillagerProfession.BUTCHER) {
            event.getTrades().get(5).add(sellToVillager(HanamiItems.YAMAZAKURA_CHERRIES.get(), 4, 1, 12, 30, 0.05F));
        }
    }
}
