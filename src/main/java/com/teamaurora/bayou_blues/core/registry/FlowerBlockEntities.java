package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.blockentity.JacarandaBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudChestBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.other.CompatMods;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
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
 *
 * <p>全部字段改为 {@code static final} 直注册（D10）：条目登记顺序即字段声明顺序
 * （4 箱 → 2 蜂箱），与基线 {@code registerChests()} / {@code registerBeehives()} 的调用顺序一致；
 * 类初始化由 {@code FlowerBlockEntities.BLOCK_ENTITIES.register(modEventBus)} 触发，早于 RegistryEvent。
 */
public class FlowerBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BayouBlues.MOD_ID);

    public static final RegistryObject<BlockEntityType<JacarandaChestBlockEntity>> JACARANDA_CHEST =
            BLOCK_ENTITIES.register("jacaranda_chest", () -> BlockEntityType.Builder.of(
                    JacarandaChestBlockEntity::new, FlowerBlocks.JACARANDA_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<JacarandaChestBlockEntity>> JACARANDA_TRAPPED_CHEST =
            BLOCK_ENTITIES.register("jacaranda_trapped_chest", () -> BlockEntityType.Builder.of(
                    JacarandaChestBlockEntity::new, FlowerBlocks.JACARANDA_TRAPPED_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<RedbudChestBlockEntity>> REDBUD_CHEST =
            BLOCK_ENTITIES.register("redbud_chest", () -> BlockEntityType.Builder.of(
                    RedbudChestBlockEntity::new, FlowerBlocks.REDBUD_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<RedbudChestBlockEntity>> REDBUD_TRAPPED_CHEST =
            BLOCK_ENTITIES.register("redbud_trapped_chest", () -> BlockEntityType.Builder.of(
                    RedbudChestBlockEntity::new, FlowerBlocks.REDBUD_TRAPPED_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<JacarandaBeehiveBlockEntity>> JACARANDA_BEEHIVE =
            ModList.get().isLoaded(CompatMods.BUZZIER_BEES)
                    ? BLOCK_ENTITIES.register("jacaranda_beehive", () -> BlockEntityType.Builder.of(
                            JacarandaBeehiveBlockEntity::new, FlowerBlocks.JACARANDA_BEEHIVE.get()).build(null))
                    : null;

    public static final RegistryObject<BlockEntityType<RedbudBeehiveBlockEntity>> REDBUD_BEEHIVE =
            ModList.get().isLoaded(CompatMods.BUZZIER_BEES)
                    ? BLOCK_ENTITIES.register("redbud_beehive", () -> BlockEntityType.Builder.of(
                            RedbudBeehiveBlockEntity::new, FlowerBlocks.REDBUD_BEEHIVE.get()).build(null))
                    : null;
}
