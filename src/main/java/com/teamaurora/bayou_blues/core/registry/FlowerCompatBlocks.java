package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudChestBlockEntity;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * P3：Quark 木制品 / 箱子 / 告示牌 / 蜂箱。
 *
 * <p>Quark 木制品统一经 {@link QuarkWoodFactory} 单组件方法注册（D11），保持原逐行顺序与燃烧值；
 * 传 {@code null} module 抑制 Quark 的 Zeta 自注册（本模组自己注册物品与渲染，方块行为不受影响）。
 */
public final class FlowerCompatBlocks {

    private FlowerCompatBlocks() {}

    static void register() {
        registerSet("jacaranda", FlowerWoodTypes.JACARANDA);
        registerSet("redbud", FlowerWoodTypes.REDBUD);
        // 蜂箱与丝柏/山樱/EM 一致：仅在 Buzzier Bees 存在时注册（见 §3.1c）。
        // 代价：全模组 7 张 *_beehive 战利品表无条件加载，未装 BB 时其 name 字段引用不存在的
        // 蜂箱物品，Forge 会报 "Couldn't parse element loot_tables ... unknown string"。
        // 仅日志、不崩溃；未装 BB 时蜂箱方块本就不存在，零功能影响。刻意接受。
        if (ModList.get().isLoaded(CompatMods.BUZZIER_BEES)) {
            BayouBlues.LOGGER.info("Buzzier Bees detected - registering beehives");
            registerBeehive("jacaranda", () -> FlowerBlockEntities.JACARANDA_BEEHIVE.get(), JacarandaBeehiveBlockEntity::new);
            registerBeehive("redbud", () -> FlowerBlockEntities.REDBUD_BEEHIVE.get(), RedbudBeehiveBlockEntity::new);
        }
    }

    private static void registerSet(String wood, WoodType woodType) {
        boolean redbud = wood.equals("redbud");

        // Quark 木制品
        QuarkWoodFactory.bookshelf(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_bookshelf", wood, 300);
        QuarkWoodFactory.verticalPlanks(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, "vertical_" + wood + "_planks", 300);
        QuarkWoodFactory.verticalSlab(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_vertical_slab",
                () -> FlowerWoodBlocks.get(wood + "_planks").get(), 150);
        QuarkWoodFactory.ladder(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_ladder", wood, 300);

        // 木柱（自研，支持挂锁链）
        RegistryObject<Block> strippedPost = QuarkWoodFactory.post(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS,
                "stripped_" + wood + "_post", null, 300);
        QuarkWoodFactory.post(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_post", strippedPost, 300);

        // 树篱三态（Quark HedgeBlock）
        QuarkWoodFactory.hedge(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_hedge",
                () -> FlowerWoodBlocks.get(wood + "_leaves").get(),
                () -> FlowerWoodBlocks.get(wood + "_leaves").get(), 300);
        QuarkWoodFactory.hedge(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, "budding_" + wood + "_hedge",
                () -> FlowerWoodBlocks.get("budding_" + wood + "_leaves").get(),
                () -> FlowerWoodBlocks.get(wood + "_leaves").get(), 300);
        QuarkWoodFactory.hedge(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, "flowering_" + wood + "_hedge",
                () -> FlowerWoodBlocks.get("flowering_" + wood + "_leaves").get(),
                () -> FlowerWoodBlocks.get(wood + "_leaves").get(), 300);

        // 树叶地毯三态（复用 Quark LeafCarpetBlock，对齐新版 Quark：strength(0F)/ignitedByLava/canSurvive）
        QuarkWoodFactory.leafCarpet(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, wood + "_leaf_carpet",
                () -> FlowerWoodBlocks.get(wood + "_leaves").get(), 300);
        QuarkWoodFactory.leafCarpet(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, "budding_" + wood + "_leaf_carpet",
                () -> FlowerWoodBlocks.get("budding_" + wood + "_leaves").get(), 300);
        QuarkWoodFactory.leafCarpet(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS, "flowering_" + wood + "_leaf_carpet",
                () -> FlowerWoodBlocks.get("flowering_" + wood + "_leaves").get(), 300);

        // 箱子 / 陷阱箱（每套木材各一个 BE 类型，与丝柏/山樱/EM 一致）
        Supplier<BlockEntityType<?>> chestType = redbud
                ? () -> FlowerBlockEntities.REDBUD_CHEST.get()
                : () -> FlowerBlockEntities.JACARANDA_CHEST.get();
        Supplier<BlockEntityType<?>> trappedChestType = redbud
                ? () -> FlowerBlockEntities.REDBUD_TRAPPED_CHEST.get()
                : () -> FlowerBlockEntities.JACARANDA_TRAPPED_CHEST.get();
        BiFunction<BlockPos, BlockState, BlockEntity> chestBEFactory = redbud
                ? RedbudChestBlockEntity::new
                : JacarandaChestBlockEntity::new;
        RegistryObject<Block> chest = QuarkWoodFactory.chest(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS,
                wood + "_chest", wood, false, chestType, chestBEFactory);
        RegistryObject<Block> trappedChest = QuarkWoodFactory.chest(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS,
                wood + "_trapped_chest", wood, true, trappedChestType, chestBEFactory);
        if (redbud) {
            FlowerBlocks.REDBUD_CHEST = chest;
            FlowerBlocks.REDBUD_TRAPPED_CHEST = trappedChest;
        } else {
            FlowerBlocks.JACARANDA_CHEST = chest;
            FlowerBlocks.JACARANDA_TRAPPED_CHEST = trappedChest;
        }

        // 告示牌（方块无物品，物品用 SignItem）
        RegistryObject<Block> sign = createNoItem(wood + "_sign",
                () -> new StandingSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SIGN), woodType));
        RegistryObject<Block> wallSign = createNoItem(wood + "_wall_sign",
                () -> new WallSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WALL_SIGN), woodType));
        FlowerBlocks.ITEMS.register(wood + "_sign",
                () -> new SignItem(new Item.Properties().stacksTo(16), sign.get(), wallSign.get()));
    }

    private static void registerBeehive(String wood, Supplier<BlockEntityType<?>> type,
                                        BiFunction<BlockPos, BlockState, BlockEntity> beFactory) {
        RegistryObject<Block> beehive = QuarkWoodFactory.beehive(FlowerBlocks.BLOCKS, FlowerBlocks.ITEMS,
                wood + "_beehive", beFactory, 300);
        if (wood.equals("redbud")) {
            FlowerBlocks.REDBUD_BEEHIVE = beehive;
        } else {
            FlowerBlocks.JACARANDA_BEEHIVE = beehive;
        }
    }

    private static RegistryObject<Block> createNoItem(String name, Supplier<? extends Block> supplier) {
        return FlowerBlocks.createBlockNoItem(name, supplier);
    }
}
