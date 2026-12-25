package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.thatch.ThatchVerticalSlabBlock;
import com.teamaurora.bayou_blues.common.blockentity.CypressChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.CypressTrappedChestBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;

public class BayouBluesBlocksQuark {
    private static final DeferredRegister<Block> BLOCKS = BayouBluesBlocks.BLOCKS;
    private static final DeferredRegister<Item> ITEMS = BayouBluesBlocks.ITEMS;

    // 这两个 Quark 类在传入非 null module 时会通过 Zeta 自注册一个 quark: 命名空间的重复物品
    // （quark:cypress_bookshelf / quark:cypress_hedge，无模型、混入原版创造栏）。本模组自己注册
    // 物品、渲染层、可燃性与颜色，因此传 null 抑制自注册；传 null 只跳过创造栏注入和
    // Zeta 渲染层注册，方块行为（形状、附魔加成等）不受影响。
    public static void register() {
        BayouBlues.LOGGER.info("Registering Quark-based cypress blocks (Quark is a mandatory dependency)");
        BayouBluesBlocks.CYPRESS_BOOKSHELF = QuarkWoodFactory.bookshelf(BLOCKS, ITEMS, "cypress_bookshelf", "cypress", 300);
        BayouBluesBlocks.VERTICAL_CYPRESS_PLANKS = QuarkWoodFactory.verticalPlanks(BLOCKS, ITEMS, "vertical_cypress_planks", -1);
        BayouBluesBlocks.CYPRESS_VERTICAL_SLAB = QuarkWoodFactory.verticalSlab(BLOCKS, ITEMS, "cypress_vertical_slab", () -> BayouBluesBlocks.CYPRESS_PLANKS.get(), 150);
        BayouBluesBlocks.CYPRESS_LADDER = QuarkWoodFactory.ladder(BLOCKS, ITEMS, "cypress_ladder", "cypress", 300);
        BayouBluesBlocks.STRIPPED_CYPRESS_POST = QuarkWoodFactory.post(BLOCKS, ITEMS, "stripped_cypress_post", null, 300);
        BayouBluesBlocks.CYPRESS_POST = QuarkWoodFactory.post(BLOCKS, ITEMS, "cypress_post", BayouBluesBlocks.STRIPPED_CYPRESS_POST, 300);
        BayouBluesBlocks.CYPRESS_HEDGE = QuarkWoodFactory.hedge(BLOCKS, ITEMS, "cypress_hedge", () -> BayouBluesBlocks.CYPRESS_LEAVES.get(), () -> BayouBluesBlocks.CYPRESS_LEAVES.get(), 300);
        BayouBluesBlocks.GOOSEBERRY_SACK = BlockFactory.block(BLOCKS, ITEMS, "gooseberry_sack", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.WOOL)));
        BayouBluesBlocks.ALGAE_THATCH_VERTICAL_SLAB = BlockFactory.block(BLOCKS, ITEMS, "algae_thatch_vertical_slab", () -> new ThatchVerticalSlabBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.5F).sound(SoundType.GRASS).noOcclusion()));
        BayouBluesBlocks.CYPRESS_CHEST = QuarkWoodFactory.chest(BLOCKS, ITEMS, "cypress_chest", "cypress", false, () -> BayouBluesBlockEntities.CYPRESS_CHEST.get(), CypressChestBlockEntity::new);
        BayouBluesBlocks.CYPRESS_TRAPPED_CHEST = QuarkWoodFactory.chest(BLOCKS, ITEMS, "cypress_trapped_chest", "cypress", true, () -> BayouBluesBlockEntities.CYPRESS_TRAPPED_CHEST.get(), CypressTrappedChestBlockEntity::new);
    }
}
