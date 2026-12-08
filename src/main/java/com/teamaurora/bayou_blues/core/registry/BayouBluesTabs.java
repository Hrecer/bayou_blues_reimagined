package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class BayouBluesTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BayouBlues.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BAYOU_BLUES_TAB = TABS.register("bayou_blues", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(BayouBluesItems.GOOSEBERRIES.get()))
                    .title(Component.translatable("itemGroup.bayou_blues"))
                    .displayItems(BayouBluesTabs::displayItems)
                    .build());

    public static final RegistryObject<CreativeModeTab> BETTER_BADLANDS_TAB = TABS.register("better_badlands", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(BayouBluesItems.SAGUARO_FLOWER.get()))
                    .title(Component.translatable("itemGroup.better_badlands"))
                    .displayItems(BayouBluesTabs::displayBetterBadlandsItems)
                    .build());

    private static void displayItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        // ── 食物：果实/浆果（原版食物栏：水果浆果在前）──
        accept(output, BayouBluesItems.GOOSEBERRIES);
        accept(output, BayouBluesItems.COOKED_GOOSEBERRIES);
        accept(output, BayouBluesItems.HONEY_GLAZED_GOOSEBERRIES);
        // ── 食物：派 / 酱 / 曲奇 / 冰棒等加工甜点 ──
        accept(output, BayouBluesItems.GOOSEBERRY_PIE);
        accept(output, BayouBluesItems.BAYOU_PIE);
        accept(output, BayouBluesItems.GOOSEBERRY_JAM);
        accept(output, BayouBluesItems.GOOSEBERRY_JAM_COOKIE);
        accept(output, BayouBluesItems.HONEY_GOOSEBERRIES_COOKIE);
        accept(output, BayouBluesItems.GOOSEBERRIES_TOMATO_JAM);
        accept(output, BayouBluesItems.GOOSEBERRIES_POPSICLE);
        // ── 食物：沙拉 / 三明治 / 熟食 ──
        accept(output, BayouBluesItems.FERN_SALAD);
        accept(output, BayouBluesItems.BAYOU_SALAD);
        accept(output, BayouBluesItems.ALGAE_SANDWICH);
        accept(output, BayouBluesItems.COOKED_ALGAE);
        // ── 食物：汤类连续（原版 stew/soup 相邻）──
        accept(output, BayouBluesItems.ALGAE_SOUP);
        accept(output, BayouBluesItems.CYPRESS_SOUP);
        accept(output, BayouBluesItems.LILY_LILY_PAD_SOUP);
        // ── 食物：饮品 ──
        accept(output, BayouBluesItems.GOOSEBERRY_JUICE);
        accept(output, BayouBluesItems.BEARD_MOSS_JUICE);
        accept(output, BayouBluesItems.BAYOU_FLOWER_TEA);
        accept(output, BayouBluesItems.GOOSEBERRIES_CYPRESS_TEA);
        accept(output, BayouBluesItems.GOOSEBERRIES_MILK_TEA);
        accept(output, BayouBluesItems.HONEY_LILY_TEA);

        // ── 丝柏木材（原版/Quark 顺序：原木→木→去皮→木板→竖木板→楼梯→台阶→竖台阶→栅栏→木柱→栅栏门→门→活板门→压力板→按钮）──
        acceptBlock(output, BayouBluesBlocks.CYPRESS_LOG);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_WOOD);
        acceptBlock(output, BayouBluesBlocks.STRIPPED_CYPRESS_LOG);
        acceptBlock(output, BayouBluesBlocks.STRIPPED_CYPRESS_WOOD);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_PLANKS);
        acceptBlock(output, BayouBluesBlocks.VERTICAL_CYPRESS_PLANKS);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_STAIRS);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_SLAB);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_VERTICAL_SLAB);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_FENCE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_POST);
        acceptBlock(output, BayouBluesBlocks.STRIPPED_CYPRESS_POST);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_FENCE_GATE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_DOOR);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_TRAPDOOR);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_PRESSURE_PLATE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_BUTTON);

        // ── 丝柏自然物（树叶→树苗→垂叶→树叶毯→树篱→膝根→枝）──
        acceptBlock(output, BayouBluesBlocks.CYPRESS_LEAVES);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_SAPLING);
        acceptBlock(output, BayouBluesBlocks.HANGING_CYPRESS_LEAVES);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_LEAF_CARPET);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_HEDGE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_KNEE);
        acceptBlock(output, BayouBluesBlocks.LARGE_CYPRESS_KNEE);
        acceptBlock(output, BayouBluesBlocks.STRIPPED_CYPRESS_KNEE);
        acceptBlock(output, BayouBluesBlocks.STRIPPED_LARGE_CYPRESS_KNEE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_BRANCH);

        // ── 丝柏木制功能件（Quark/原版功能栏顺序：梯子→蜂箱→书架→告示牌→箱子）──
        acceptBlock(output, BayouBluesBlocks.CYPRESS_LADDER);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_BEEHIVE);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_BOOKSHELF);
        accept(output, BayouBluesItems.CYPRESS_SIGN);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_CHEST);
        acceptBlock(output, BayouBluesBlocks.CYPRESS_TRAPPED_CHEST);

        // ── 藻席 / 储物 ──
        acceptBlock(output, BayouBluesBlocks.ALGAE_THATCH);
        acceptBlock(output, BayouBluesBlocks.ALGAE_THATCH_SLAB);
        acceptBlock(output, BayouBluesBlocks.ALGAE_THATCH_STAIRS);
        acceptBlock(output, BayouBluesBlocks.ALGAE_THATCH_VERTICAL_SLAB);
        acceptBlock(output, BayouBluesBlocks.GOOSEBERRY_SACK);

        // ── 水生 / 沼泽植物（藻方块→睡莲→苔藓→大蕨→鸢尾，对应原版自然栏水生段）──
        accept(output, BayouBluesItems.ALGAE);
        accept(output, BayouBluesItems.BLUE_LILY);
        accept(output, BayouBluesItems.LIGHT_BLUE_LILY);
        accept(output, BayouBluesItems.CYAN_LILY);
        accept(output, BayouBluesItems.LIGHT_GRAY_LILY);
        accept(output, BayouBluesItems.WHITE_LILY);
        accept(output, BayouBluesItems.MAGENTA_LILY);
        accept(output, BayouBluesItems.PINK_LILY);
        accept(output, BayouBluesItems.PURPLE_LILY);
        acceptBlock(output, BayouBluesBlocks.BEARD_MOSS);
        acceptBlock(output, BayouBluesBlocks.BEARD_MOSS_BLOCK);
        acceptBlock(output, BayouBluesBlocks.GIANT_FERN);
        acceptBlock(output, BayouBluesBlocks.WATER_IRIS);

        // ── 交通（船按原版属工具栏；受"不跨栏"约束留在本栏，放末尾不打头）──
        accept(output, BayouBluesItems.CYPRESS_BOAT);
    }

    private static void displayBetterBadlandsItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        // ── 引火物（原版顺序：方块→楼梯→台阶→竖台阶）──
        acceptBlock(output, BayouBluesBlocksBadlands.KINDLING);
        acceptBlock(output, BayouBluesBlocksBadlands.KINDLING_STAIRS);
        acceptBlock(output, BayouBluesBlocksBadlands.KINDLING_SLAB);
        acceptBlock(output, BayouBluesBlocksBadlands.KINDLING_VERTICAL_SLAB);

        // ── 萨瓜罗 ──
        acceptBlock(output, BayouBluesBlocksBadlands.SAGUARO_CACTUS);
        acceptBlock(output, BayouBluesBlocksBadlands.SMALL_SAGUARO_CACTUS);
        accept(output, BayouBluesItems.SAGUARO_FLOWER);

        // ── 陶瓦灯（无色 + 16 色按原版染色方块序：白→淡灰→灰→黑→棕→红→橙→黄→黄绿→绿→青→淡蓝→蓝→紫→品红→粉）──
        acceptBlock(output, BayouBluesBlocksBadlands.TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.WHITE_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.LIGHT_GRAY_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.GRAY_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.BLACK_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.BROWN_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.RED_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.ORANGE_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.YELLOW_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.LIME_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.GREEN_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.CYAN_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.LIGHT_BLUE_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.BLUE_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.PURPLE_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.MAGENTA_TERRACOTTA_LAMP);
        acceptBlock(output, BayouBluesBlocksBadlands.PINK_TERRACOTTA_LAMP);
    }

    private static void accept(CreativeModeTab.Output output, RegistryObject<Item> item) {
        output.accept(item.get());
    }

    private static void acceptBlock(CreativeModeTab.Output output, RegistryObject<Block> block) {
        if (block != null) {
            output.accept(block.get());
        }
    }
}
