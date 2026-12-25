package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.blockentity.JacarandaBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudChestBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 方块实体注册表。
 *
 * <p>箱子：每套木材普通箱/陷阱箱各一个 BE 类型（与丝柏/山樱/EM 一致；
 * 贴图由 {@link com.teamaurora.bayou_blues.client.ChestSkinRenderer} 按方块判定，
 * 拆分只用于精确 validBlocks 校验）。
 * 蜂箱：与方块一致，仅在装有 Buzzier Bees 时注册（不依赖其类）。
 */
public class FlowerBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BayouBlues.MOD_ID);

    public static RegistryObject<BlockEntityType<JacarandaChestBlockEntity>> JACARANDA_CHEST;
    public static RegistryObject<BlockEntityType<JacarandaChestBlockEntity>> JACARANDA_TRAPPED_CHEST;
    public static RegistryObject<BlockEntityType<RedbudChestBlockEntity>> REDBUD_CHEST;
    public static RegistryObject<BlockEntityType<RedbudChestBlockEntity>> REDBUD_TRAPPED_CHEST;
    public static RegistryObject<BlockEntityType<JacarandaBeehiveBlockEntity>> JACARANDA_BEEHIVE;
    public static RegistryObject<BlockEntityType<RedbudBeehiveBlockEntity>> REDBUD_BEEHIVE;

    /** 在注册箱子方块之后调用。 */
    public static void registerChests() {
        JACARANDA_CHEST = BLOCK_ENTITIES.register("jacaranda_chest", () -> BlockEntityType.Builder.of(
                JacarandaChestBlockEntity::new, FlowerBlocks.JACARANDA_CHEST.get()).build(null));
        JACARANDA_TRAPPED_CHEST = BLOCK_ENTITIES.register("jacaranda_trapped_chest", () -> BlockEntityType.Builder.of(
                JacarandaChestBlockEntity::new, FlowerBlocks.JACARANDA_TRAPPED_CHEST.get()).build(null));
        REDBUD_CHEST = BLOCK_ENTITIES.register("redbud_chest", () -> BlockEntityType.Builder.of(
                RedbudChestBlockEntity::new, FlowerBlocks.REDBUD_CHEST.get()).build(null));
        REDBUD_TRAPPED_CHEST = BLOCK_ENTITIES.register("redbud_trapped_chest", () -> BlockEntityType.Builder.of(
                RedbudChestBlockEntity::new, FlowerBlocks.REDBUD_TRAPPED_CHEST.get()).build(null));
    }

    /** 在注册蜂箱方块之后调用。 */
    public static void registerBeehives() {
        JACARANDA_BEEHIVE = BLOCK_ENTITIES.register("jacaranda_beehive", () -> BlockEntityType.Builder.of(
                JacarandaBeehiveBlockEntity::new, FlowerBlocks.JACARANDA_BEEHIVE.get()).build(null));
        REDBUD_BEEHIVE = BLOCK_ENTITIES.register("redbud_beehive", () -> BlockEntityType.Builder.of(
                RedbudBeehiveBlockEntity::new, FlowerBlocks.REDBUD_BEEHIVE.get()).build(null));
    }
}
