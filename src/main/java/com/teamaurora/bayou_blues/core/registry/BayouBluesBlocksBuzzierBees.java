package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.FlowerBeehiveBlock;
import com.teamaurora.bayou_blues.common.blockentity.CypressBeehiveBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Buzzier Bees 兼容方块：与花田、山樱、EM 一致，仅在 Buzzier Bees 在场时由
 * {@link BayouBluesBlocks#registerCompatBlocks()} 调用注册。
 */
public class BayouBluesBlocksBuzzierBees {

    public static RegistryObject<Block> CYPRESS_BEEHIVE;

    public static void register() {
        BayouBlues.LOGGER.info("Registering Buzzier Bees compatibility blocks");

        CYPRESS_BEEHIVE = createCompatBlock("cypress_beehive",
                () -> new FlowerBeehiveBlock(CypressBeehiveBlockEntity::new, BlockBehaviour.Properties.copy(Blocks.BEEHIVE)));
    }

    private static RegistryObject<Block> createCompatBlock(String name, Supplier<Block> block) {
        return BlockFactory.block(BayouBluesBlocks.BLOCKS, BayouBluesBlocks.ITEMS, name, block);
    }
}
