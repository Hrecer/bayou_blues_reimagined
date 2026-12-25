package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.blockentity.CypressBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.CypressChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.CypressTrappedChestBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.other.CompatMods;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 丝柏箱子/蜂箱的方块实体类型。
 * <p>
 * 方块本体复用 Quark 的 {@link org.violetmoon.quark.content.building.block.VariantChestBlock}
 * （module 传 null 跳过 Zeta 自注册），但方块实体类型必须自持：Quark 的
 * variant_chest BE 类型在 ZRegister.Post 时按当时已登记的方块列表构建，
 * 而外部模组的构造与 Quark 构造在 FML 下并行执行，存在竞态，不能依赖。
 *
 * <p>与全模组一致，丝柏箱子与陷阱箱分成两个 BE 类型以精确绑定各自的 validBlocks；
 * 客户端陷阱箱贴图由 {@link com.teamaurora.bayou_blues.client.ChestSkinRenderer} 按方块判定。
 *
 * <p>{@code CYPRESS_BEEHIVE} 改为 {@code static final} 直注册（D10）：仅在 Buzzier Bees 存在时
 * 于字段内三目登记（缺席时字段为 null，等价于原先未被回填）。条目顺序为 箱/陷阱箱/蜂箱，
 * 与基线一致；类初始化由 {@code BLOCK_ENTITIES.register(modEventBus)} 触发，早于 RegistryEvent。
 */
public class BayouBluesBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BayouBlues.MOD_ID);

    public static final RegistryObject<BlockEntityType<CypressChestBlockEntity>> CYPRESS_CHEST =
            BLOCK_ENTITIES.register("cypress_chest", () -> BlockEntityType.Builder.of(
                    CypressChestBlockEntity::new,
                    BayouBluesBlocks.CYPRESS_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<CypressTrappedChestBlockEntity>> CYPRESS_TRAPPED_CHEST =
            BLOCK_ENTITIES.register("cypress_trapped_chest", () -> BlockEntityType.Builder.of(
                    CypressTrappedChestBlockEntity::new,
                    BayouBluesBlocks.CYPRESS_TRAPPED_CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<CypressBeehiveBlockEntity>> CYPRESS_BEEHIVE =
            ModList.get().isLoaded(CompatMods.BUZZIER_BEES)
                    ? BLOCK_ENTITIES.register("cypress_beehive", () -> BlockEntityType.Builder.of(
                            CypressBeehiveBlockEntity::new,
                            BayouBluesBlocks.CYPRESS_BEEHIVE.get()).build(null))
                    : null;
}
