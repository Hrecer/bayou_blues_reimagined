package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.blockentity.CypressBeehiveBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

/**
 * Buzzier Bees 兼容方块：与花田、山樱、EM 一致，仅在 Buzzier Bees 在场时由
 * {@link BayouBluesBlocks#registerCompatBlocks()} 调用注册。
 */
public class BayouBluesBlocksBuzzierBees {

    public static RegistryObject<Block> CYPRESS_BEEHIVE;

    public static void register() {
        BayouBlues.LOGGER.info("Registering Buzzier Bees compatibility blocks");

        CYPRESS_BEEHIVE = QuarkWoodFactory.beehive(BayouBluesBlocks.BLOCKS, BayouBluesBlocks.ITEMS,
                "cypress_beehive", CypressBeehiveBlockEntity::new, -1);
    }
}
