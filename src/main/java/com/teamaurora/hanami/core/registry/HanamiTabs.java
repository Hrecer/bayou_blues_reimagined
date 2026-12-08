package com.teamaurora.hanami.core.registry;

import com.teamaurora.hanami.common.util.HanamiBlockUtils;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 私有创造页（id=hanami，图标山樱花）。
 *
 * <p>1.16 全部物品都进私有栏，Blueprint 的"插在原版锚点后"在私有栏里恒退化为追加（§2.1），
 * 1.20.1 按注册顺序 {@code accept} 即完全等价。物品注册顺序：先方块物品（HanamiBlocks.ITEMS），
 * 后独立物品（HanamiItems.ITEMS）。
 */
public class HanamiTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Hanami.MODID);

    public static final RegistryObject<CreativeModeTab> HANAMI_TAB = TABS.register("hanami", () ->
            CreativeModeTab.builder()
                    .icon(HanamiTabs::makeIcon)
                    .title(Component.translatable("itemGroup.hanami"))
                    .displayItems(HanamiTabs::displayItems)
                    .build());

    private static ItemStack makeIcon() {
        for (RegistryObject<Item> item : HanamiItems.ITEMS.getEntries()) {
            if (item.getId().getPath().equals("yamazakura_flower")) {
                return new ItemStack(item.get());
            }
        }
        return ItemStack.EMPTY;
    }

    private static void displayItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        // ── 木材段（原版黄金序：原木→木→去皮→木板→竖木板→楼梯→台阶→竖台阶→栅栏→栅栏门→门→活板门→压力板→按钮）──
        blockItem(output, "yamazakura_log");
        blockItem(output, "yamazakura_wood");
        blockItem(output, "stripped_yamazakura_log");
        blockItem(output, "stripped_yamazakura_wood");
        blockItem(output, "yamazakura_planks");
        blockItem(output, "vertical_yamazakura_planks");
        blockItem(output, "yamazakura_stairs");
        blockItem(output, "yamazakura_slab");
        blockItem(output, "yamazakura_vertical_slab");
        blockItem(output, "yamazakura_fence");
        blockItem(output, "yamazakura_fence_gate");
        blockItem(output, "yamazakura_door");
        blockItem(output, "yamazakura_trapdoor");
        blockItem(output, "yamazakura_pressure_plate");
        blockItem(output, "yamazakura_button");

        // ── 自然物（树叶→樱桃叶→树叶毯→树苗）──
        blockItem(output, "yamazakura_leaves");
        blockItem(output, "cherry_yamazakura_leaves");
        blockItem(output, "yamazakura_leaf_carpet");
        blockItem(output, "yamazakura_sapling");

        // ── 功能件（原版功能栏序：梯子→蜂箱→书架→告示牌→箱子）──
        blockItem(output, "yamazakura_ladder");
        blockItem(output, "yamazakura_beehive");
        blockItem(output, "yamazakura_bookshelf");
        blockItem(output, "yamazakura_sign");
        blockItem(output, "yamazakura_chest");
        blockItem(output, "yamazakura_trapped_chest");

        // ── 花 / 杂项方块 ──
        blockItem(output, "azalea_bush");
        blockItem(output, "blomb");
        blockItem(output, "yamazakura_cherry_sack");

        // ── 食物（果实→汁→酒→派→蛋糕）──
        output.accept(HanamiItems.YAMAZAKURA_CHERRIES.get());
        output.accept(HanamiItems.YAMAZAKURA_CHERRY_JUICE.get());
        output.accept(HanamiItems.YAMAZAKURA_CHERRY_KOMBUCHA.get());
        output.accept(HanamiItems.YAMAZAKURA_CHERRY_PIE.get());
        output.accept(HanamiItems.BLACK_FOREST_GATEAU.get());

        // ── 花物品 ──
        output.accept(HanamiItems.YAMAZAKURA_FLOWER.get());

        // ── 交通（船按原版属工具栏；受"不跨栏"约束留在本栏，放末尾不打头）──
        output.accept(HanamiItems.YAMAZAKURA_BOAT.get());
    }

    /** 按路径取方块物品，保留兼容过滤（quark / buzzier_bees 未加载时不展示）。 */
    private static void blockItem(CreativeModeTab.Output output, String path) {
        HanamiBlocks.ITEMS.getEntries().stream()
                .filter(r -> r.getId().getPath().equals(path))
                .findFirst()
                .filter(HanamiBlockUtils::isAvailableForTab)
                .ifPresent(r -> output.accept(r.get()));
    }
}
