package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.bayou_blues.common.block.FlowerBeehiveBlock;
import com.teamaurora.bayou_blues.common.block.FlowerChestBlock;
import com.teamaurora.bayou_blues.common.block.FlowerTrappedChestBlock;
import com.teamaurora.bayou_blues.common.block.WoodPostBlock;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.JacarandaChestBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudBeehiveBlockEntity;
import com.teamaurora.bayou_blues.common.blockentity.RedbudChestBlockEntity;
import com.teamaurora.bayou_blues.common.item.FlowerChestItem;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.content.building.block.HedgeBlock;
import org.violetmoon.quark.content.building.block.VariantBookshelfBlock;
import org.violetmoon.quark.content.building.block.VariantLadderBlock;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;

import java.util.function.Supplier;

/**
 * P3：Quark 木制品 / 箱子 / 告示牌 / 蜂箱。
 *
 * <p>Quark 的 VariantBookshelfBlock / HedgeBlock 在传入非 null module 时会通过 Zeta
 * 自注册一个 {@code quark:} 命名空间的重复物品（无模型、混入创造栏）。本模组自己注册
 * 物品与渲染，因此传 null 抑制自注册；传 null 只跳过创造栏注入和 Zeta 渲染层注册，
 * 方块行为不受影响。
 */
public final class FlowerCompatBlocks {

    private FlowerCompatBlocks() {}

    static void register() {
        FlowerBlockEntities.registerChests();
        registerSet("jacaranda", FlowerWoodTypes.JACARANDA);
        registerSet("redbud", FlowerWoodTypes.REDBUD);
        // 蜂箱与丝柏/山樱/EM 一致：仅在 Buzzier Bees 存在时注册（见 §3.1c）。
        // 代价：全模组 7 张 *_beehive 战利品表无条件加载，未装 BB 时其 name 字段引用不存在的
        // 蜂箱物品，Forge 会报 "Couldn't parse element loot_tables ... unknown string"。
        // 仅日志、不崩溃；未装 BB 时蜂箱方块本就不存在，零功能影响。刻意接受。
        if (ModList.get().isLoaded(CompatMods.BUZZIER_BEES)) {
            BayouBlues.LOGGER.info("Buzzier Bees detected - registering beehives");
            FlowerBlockEntities.registerBeehives();
            registerBeehive("jacaranda", () -> FlowerBlockEntities.JACARANDA_BEEHIVE.get(), JacarandaBeehiveBlockEntity::new);
            registerBeehive("redbud", () -> FlowerBlockEntities.REDBUD_BEEHIVE.get(), RedbudBeehiveBlockEntity::new);
        }
    }

    private static void registerSet(String wood, WoodType woodType) {
        boolean redbud = wood.equals("redbud");

        // Quark 木制品
        createFuel(wood + "_bookshelf",
                () -> new VariantBookshelfBlock(wood, null, true, SoundType.WOOD), 300);
        createFuel("vertical_" + wood + "_planks",
                () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)), 300);
        createFuel(wood + "_vertical_slab",
                () -> new VerticalSlabBlock(() -> FlowerWoodBlocks.get(wood + "_planks").get(),
                        BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)), 150);
        createFuel(wood + "_ladder",
                () -> new VariantLadderBlock(wood, null, BlockBehaviour.Properties.copy(Blocks.LADDER).noOcclusion(), true), 300);

        // 木柱（自研，支持挂锁链）
        RegistryObject<Block> strippedPost = createFuel("stripped_" + wood + "_post",
                () -> new WoodPostBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)), 300);
        createFuel(wood + "_post",
                () -> new WoodPostBlock(strippedPost, BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)), 300);

        // 树篱三态（Quark HedgeBlock）
        createFuel(wood + "_hedge",
                () -> new HedgeBlock(wood + "_hedge", null,
                        FlowerWoodBlocks.get(wood + "_leaves").get(),
                        FlowerWoodBlocks.get(wood + "_leaves").get()), 300);
        createFuel("budding_" + wood + "_hedge",
                () -> new HedgeBlock("budding_" + wood + "_hedge", null,
                        FlowerWoodBlocks.get("budding_" + wood + "_leaves").get(),
                        FlowerWoodBlocks.get(wood + "_leaves").get()), 300);
        createFuel("flowering_" + wood + "_hedge",
                () -> new HedgeBlock("flowering_" + wood + "_hedge", null,
                        FlowerWoodBlocks.get("flowering_" + wood + "_leaves").get(),
                        FlowerWoodBlocks.get(wood + "_leaves").get()), 300);

        // 树叶地毯三态（复用 Quark LeafCarpetBlock，对齐新版 Quark：strength(0F)/ignitedByLava/canSurvive）
        createFuel(wood + "_leaf_carpet",
                () -> new org.violetmoon.quark.content.building.block.LeafCarpetBlock(wood + "_leaf_carpet",
                        FlowerWoodBlocks.get(wood + "_leaves").get(), null), 300);
        createFuel("budding_" + wood + "_leaf_carpet",
                () -> new org.violetmoon.quark.content.building.block.LeafCarpetBlock("budding_" + wood + "_leaf_carpet",
                        FlowerWoodBlocks.get("budding_" + wood + "_leaves").get(), null), 300);
        createFuel("flowering_" + wood + "_leaf_carpet",
                () -> new org.violetmoon.quark.content.building.block.LeafCarpetBlock("flowering_" + wood + "_leaf_carpet",
                        FlowerWoodBlocks.get("flowering_" + wood + "_leaves").get(), null), 300);

        // 箱子 / 陷阱箱（每套木材各一个 BE 类型，与丝柏/山樱/EM 一致）
        Supplier<BlockEntityType<?>> chestType = redbud
                ? () -> FlowerBlockEntities.REDBUD_CHEST.get()
                : () -> FlowerBlockEntities.JACARANDA_CHEST.get();
        Supplier<BlockEntityType<?>> trappedChestType = redbud
                ? () -> FlowerBlockEntities.REDBUD_TRAPPED_CHEST.get()
                : () -> FlowerBlockEntities.JACARANDA_TRAPPED_CHEST.get();
        RegistryObject<Block> chest = createChest(wood + "_chest",
                () -> new FlowerChestBlock(wood, () -> (BlockEntityType) chestType.get(),
                        redbud ? RedbudChestBlockEntity::new : JacarandaChestBlockEntity::new,
                        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD)),
                chestType);
        RegistryObject<Block> trappedChest = createChest(wood + "_trapped_chest",
                () -> new FlowerTrappedChestBlock(wood, () -> (BlockEntityType) trappedChestType.get(),
                        redbud ? RedbudChestBlockEntity::new : JacarandaChestBlockEntity::new,
                        BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD)),
                trappedChestType);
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
                                        java.util.function.BiFunction<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.BlockEntity> beFactory) {
        RegistryObject<Block> beehive = createFuel(wood + "_beehive",
                () -> new FlowerBeehiveBlock(beFactory, BlockBehaviour.Properties.copy(Blocks.BEEHIVE)), 300);
        if (wood.equals("redbud")) {
            FlowerBlocks.REDBUD_BEEHIVE = beehive;
        } else {
            FlowerBlocks.JACARANDA_BEEHIVE = beehive;
        }
    }

    private static RegistryObject<Block> createNoItem(String name, Supplier<? extends Block> supplier) {
        return FlowerBlocks.createBlockNoItem(name, supplier);
    }

    private static RegistryObject<Block> createFuel(String name, Supplier<? extends Block> supplier, int burnTime) {
        RegistryObject<Block> block = FlowerBlocks.BLOCKS.register(name, supplier);
        FlowerBlocks.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
                return burnTime;
            }
        });
        return block;
    }

    private static RegistryObject<Block> createChest(String name, Supplier<? extends Block> supplier,
                                                     Supplier<BlockEntityType<?>> beType) {
        RegistryObject<Block> block = FlowerBlocks.BLOCKS.register(name, supplier);
        FlowerBlocks.ITEMS.register(name, () -> new FlowerChestItem(block.get(), new Item.Properties(), beType));
        return block;
    }
}
