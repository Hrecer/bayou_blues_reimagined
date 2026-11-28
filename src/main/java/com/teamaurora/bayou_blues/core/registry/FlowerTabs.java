package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 独立创造标签页。
 *
 * <p>1.20.1 里物品必须显式加进某个 CreativeModeTab，否则连搜索栏都搜不到——
 * 这也是 P3 交付后"完全搜不到"的原因。本类按 1.16.5 的原版顺序铺开全部内容。
 */
public class FlowerTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BayouBlues.MOD_ID);

    public static final RegistryObject<CreativeModeTab> FLOWER_TAB = TABS.register("abundance", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(FlowerItems.LAVENDER.get()))
                    .title(Component.translatable("itemGroup.abundance"))
                    .displayItems(FlowerTabs::displayItems)
                    .build());

    private static void displayItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        // ── 蓝花楹 ──────────────────────────────────────────────────────
        acceptBlock(output, "jacaranda_log");
        acceptBlock(output, "jacaranda_wood");
        acceptBlock(output, "stripped_jacaranda_log");
        acceptBlock(output, "stripped_jacaranda_wood");
        acceptBlock(output, "jacaranda_planks");
        acceptBlock(output, "vertical_jacaranda_planks");
        acceptBlock(output, "jacaranda_slab");
        acceptBlock(output, "jacaranda_vertical_slab");
        acceptBlock(output, "jacaranda_stairs");
        acceptBlock(output, "jacaranda_fence");
        acceptBlock(output, "jacaranda_fence_gate");
        acceptBlock(output, "jacaranda_door");
        acceptBlock(output, "jacaranda_trapdoor");
        acceptBlock(output, "jacaranda_pressure_plate");
        acceptBlock(output, "jacaranda_button");
        acceptBlock(output, "jacaranda_ladder");
        acceptBlock(output, "jacaranda_post");
        acceptBlock(output, "stripped_jacaranda_post");
        acceptBlock(output, "jacaranda_bookshelf");
        acceptBlock(output, "jacaranda_sign");
        acceptBlock(output, "jacaranda_chest");
        acceptBlock(output, "jacaranda_trapped_chest");
        acceptBlock(output, "jacaranda_beehive");
        acceptBlock(output, "jacaranda_leaves");
        acceptBlock(output, "budding_jacaranda_leaves");
        acceptBlock(output, "flowering_jacaranda_leaves");
        acceptBlock(output, "jacaranda_sapling");
        acceptBlock(output, "jacaranda_leaf_carpet");
        acceptBlock(output, "budding_jacaranda_leaf_carpet");
        acceptBlock(output, "flowering_jacaranda_leaf_carpet");
        acceptBlock(output, "jacaranda_hedge");
        acceptBlock(output, "budding_jacaranda_hedge");
        acceptBlock(output, "flowering_jacaranda_hedge");
        acceptItem(output, FlowerItems.JACARANDA_BOAT);

        // ── 紫荆 ────────────────────────────────────────────────────────
        acceptBlock(output, "redbud_log");
        acceptBlock(output, "redbud_wood");
        acceptBlock(output, "stripped_redbud_log");
        acceptBlock(output, "stripped_redbud_wood");
        acceptBlock(output, "flowering_redbud_log");
        acceptBlock(output, "flowering_redbud_wood");
        acceptBlock(output, "redbud_planks");
        acceptBlock(output, "vertical_redbud_planks");
        acceptBlock(output, "redbud_slab");
        acceptBlock(output, "redbud_vertical_slab");
        acceptBlock(output, "redbud_stairs");
        acceptBlock(output, "redbud_fence");
        acceptBlock(output, "redbud_fence_gate");
        acceptBlock(output, "redbud_door");
        acceptBlock(output, "redbud_trapdoor");
        acceptBlock(output, "redbud_pressure_plate");
        acceptBlock(output, "redbud_button");
        acceptBlock(output, "redbud_ladder");
        acceptBlock(output, "redbud_post");
        acceptBlock(output, "stripped_redbud_post");
        acceptBlock(output, "redbud_bookshelf");
        acceptBlock(output, "redbud_sign");
        acceptBlock(output, "redbud_chest");
        acceptBlock(output, "redbud_trapped_chest");
        acceptBlock(output, "redbud_beehive");
        acceptBlock(output, "redbud_leaves");
        acceptBlock(output, "budding_redbud_leaves");
        acceptBlock(output, "flowering_redbud_leaves");
        acceptBlock(output, "redbud_sapling");
        acceptBlock(output, "flowering_redbud_sapling");
        acceptBlock(output, "redbud_leaf_carpet");
        acceptBlock(output, "budding_redbud_leaf_carpet");
        acceptBlock(output, "flowering_redbud_leaf_carpet");
        acceptBlock(output, "redbud_hedge");
        acceptBlock(output, "budding_redbud_hedge");
        acceptBlock(output, "flowering_redbud_hedge");
        acceptItem(output, FlowerItems.REDBUD_BOAT);

        // ── P4：花与植物 ────────────────────────────────────────────────
        acceptItem(output, FlowerItems.LAVENDER);
        acceptBlock(output, "lavender_blossom_carpet");
        acceptBlock(output, "lavender_basket");
        acceptBlock(output, "sunny_marigold");
        acceptBlock(output, "shady_marigold");
        acceptBlock(output, "tall_marigold");
        acceptBlock(output, "amaranthus");
        acceptBlock(output, "chicory");
        acceptBlock(output, "nemophila");
        acceptBlock(output, "purple_african_daisy");
        acceptBlock(output, "yellow_african_daisy");
        acceptBlock(output, "sunflower_seed_sack");
        acceptItem(output, FlowerItems.LAVENDER_BLOSSOMS);
        acceptItem(output, FlowerItems.LAVENDER_SALAD);
        acceptItem(output, FlowerItems.LAVENDER_TEA);
        acceptItem(output, FlowerItems.SUNFLOWER_SEEDS);

        // ── P11：七色雏菊 ──────────────────────────────────────────────
        acceptBlock(output, "pink_daisy");
        acceptBlock(output, "purple_daisy");
        acceptBlock(output, "magenta_daisy");
        acceptBlock(output, "yellow_daisy");
        acceptBlock(output, "orange_daisy");
        acceptBlock(output, "red_daisy");
        acceptBlock(output, "blue_daisy");

        // ── P11：蓝花楹变种（树叶三态 + 树苗）──────────────────────────
        acceptBlock(output, "blue_jacaranda_leaves");
        acceptBlock(output, "budding_blue_jacaranda_leaves");
        acceptBlock(output, "flowering_blue_jacaranda_leaves");
        acceptBlock(output, "blue_jacaranda_sapling");

        // ── P11：新花 8 种 ────────────────────────────────────────────
        acceptBlock(output, "begonia");
        acceptBlock(output, "carnation");
        acceptBlock(output, "chrysanthemum");
        acceptBlock(output, "dianthus");
        acceptBlock(output, "fiddleneck");
        acceptBlock(output, "heather");
        acceptBlock(output, "myosotis");
        acceptBlock(output, "heliconia");

        // ── P11：菊苣群落 / 小金盏花 / 粉色花瓣地毯 ─────────────────────
        acceptBlock(output, "chicory_colony");
        acceptBlock(output, "small_marigold");
        acceptBlock(output, "pink_blossom_carpet");

        // ── P11：热带植被 ─────────────────────────────────────────────
        acceptBlock(output, "thunbergia_vine");
        acceptBlock(output, "thunbergia_jungle_leaves");
        acceptBlock(output, "tropical_grass");
        acceptBlock(output, "tropical_fern");

        // ── P11：配套物品 ─────────────────────────────────────────────
        acceptItem(output, FlowerItems.CHICORY_ROOTS);
        acceptItem(output, FlowerItems.PINK_BLOSSOMS);

        // ── Screecher 子项目 ─────────────────────────────────────────
        acceptItem(output, FlowerItems.SCREECHER_TAIL);
        acceptItem(output, FlowerItems.SCREECHER_SPAWN_EGG);

        // ── 咖啡子系统 ───────────────────────────────────────────────
        acceptBlock(output, "coffee_shrub");
        acceptItem(output, FlowerItems.COFFEE_SEEDS);
        acceptItem(output, FlowerItems.COFFEE_BEANS);
        acceptItem(output, FlowerItems.ROASTED_COFFEE_BEANS);
        acceptItem(output, FlowerItems.GROUND_COFFEE);
        acceptItem(output, FlowerItems.COFFEE);
        acceptItem(output, FlowerItems.LATTE);
        acceptItem(output, FlowerItems.GROUND_CHICORY);
        acceptItem(output, FlowerItems.CHICORY_COFFEE);
    }

    private static void acceptBlock(CreativeModeTab.Output output, String path) {
        var entry = FlowerBlocks.BLOCKS.getEntries().stream()
                .filter(r -> r.getId().getPath().equals(path)).findFirst();
        entry.ifPresent(r -> output.accept(r.get()));
    }

    private static void acceptItem(CreativeModeTab.Output output, RegistryObject<? extends net.minecraft.world.item.Item> item) {
        output.accept(item.get());
    }
}
