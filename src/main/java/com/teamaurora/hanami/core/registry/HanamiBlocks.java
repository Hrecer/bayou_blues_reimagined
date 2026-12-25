package com.teamaurora.hanami.core.registry;

import com.teamaurora.bayou_blues.common.block.FlowerBeehiveBlock;
import com.teamaurora.bayou_blues.common.block.FlowerChestBlock;
import com.teamaurora.bayou_blues.common.block.FlowerTrappedChestBlock;
import com.teamaurora.bayou_blues.common.block.StrippablePillarBlock;
import com.teamaurora.bayou_blues.common.item.FlowerChestItem;
import com.teamaurora.hanami.common.block.AzaleaBushBlock;
import com.teamaurora.hanami.common.block.BlackForestGateauBlock;
import com.teamaurora.hanami.common.block.BlombBlock;
import com.teamaurora.hanami.common.block.CherryYamazakuraLeavesBlock;
import com.teamaurora.hanami.common.block.YamazakuraLeavesBlock;
import com.teamaurora.hanami.common.block.trees.YamazakuraTreeGrower;
import com.teamaurora.hanami.common.blockentity.YamazakuraBeehiveBlockEntity;
import com.teamaurora.hanami.common.blockentity.YamazakuraChestBlockEntity;
import com.teamaurora.hanami.common.blockentity.YamazakuraTrappedChestBlockEntity;
import com.teamaurora.hanami.common.util.HanamiBlockUtils;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.violetmoon.quark.content.building.block.VariantBookshelfBlock;
import org.violetmoon.quark.content.building.block.VariantLadderBlock;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;

/**
 * 32 个方块。声明顺序严格照 1.16 {@code HanamiBlocks} 的字段顺序，
 * 即 1.16 实际注册顺序 = 创造页展示顺序（方案 §2.1）。
 *
 * <p>合并后：箱子/陷阱箱复用宿主 {@link FlowerChestBlock}/{@link FlowerTrappedChestBlock}
 * （Quark 范式 + 宿主已补燃料），蜂巢复用宿主 {@link FlowerBeehiveBlock}（仅在 Buzzier Bees
 * 在场时由 {@link #registerBeehive()} 注册），告示牌直接用原版 {@link StandingSignBlock}/{@link WallSignBlock}。
 */
public class HanamiBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Hanami.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Hanami.MODID);

    // ── 木套装 15（13 + 立牌/墙牌）────────────────────────────────────────
    public static final RegistryObject<Block> STRIPPED_YAMAZAKURA_LOG = HanamiBlockUtils.createBlock("stripped_yamazakura_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)));
    public static final RegistryObject<Block> YAMAZAKURA_LOG = HanamiBlockUtils.createBlock("yamazakura_log",
            () -> new StrippablePillarBlock(STRIPPED_YAMAZAKURA_LOG, BlockBehaviour.Properties.copy(Blocks.OAK_LOG)));
    public static final RegistryObject<Block> STRIPPED_YAMAZAKURA_WOOD = HanamiBlockUtils.createBlock("stripped_yamazakura_wood",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_WOOD)));
    public static final RegistryObject<Block> YAMAZAKURA_WOOD = HanamiBlockUtils.createBlock("yamazakura_wood",
            () -> new StrippablePillarBlock(STRIPPED_YAMAZAKURA_WOOD, BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)));
    public static final RegistryObject<Block> YAMAZAKURA_PLANKS = HanamiBlockUtils.createBlock("yamazakura_planks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> YAMAZAKURA_SLAB = HanamiBlockUtils.createBlock("yamazakura_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)));
    public static final RegistryObject<Block> YAMAZAKURA_STAIRS = HanamiBlockUtils.createBlock("yamazakura_stairs",
            () -> new StairBlock(YAMAZAKURA_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)));
    public static final RegistryObject<Block> YAMAZAKURA_PRESSURE_PLATE = HanamiBlockUtils.createBlock("yamazakura_pressure_plate",
            () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
                    BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE), HanamiWoodTypes.YAMAZAKURA_BLOCK_SET));
    public static final RegistryObject<Block> YAMAZAKURA_FENCE = HanamiBlockUtils.createBlock("yamazakura_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)));
    public static final RegistryObject<Block> YAMAZAKURA_FENCE_GATE = HanamiBlockUtils.createBlock("yamazakura_fence_gate",
            () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE), HanamiWoodTypes.YAMAZAKURA));
    public static final RegistryObject<Block> YAMAZAKURA_BUTTON = HanamiBlockUtils.createBlock("yamazakura_button",
            () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON), HanamiWoodTypes.YAMAZAKURA_BLOCK_SET, 30, true));
    public static final RegistryObject<Block> YAMAZAKURA_TRAPDOOR = HanamiBlockUtils.createBlock("yamazakura_trapdoor",
            () -> new TrapDoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR).noOcclusion(), HanamiWoodTypes.YAMAZAKURA_BLOCK_SET));
    public static final RegistryObject<Block> YAMAZAKURA_DOOR = HanamiBlockUtils.createBlock("yamazakura_door",
            () -> new DoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_DOOR).noOcclusion(), HanamiWoodTypes.YAMAZAKURA_BLOCK_SET));
    public static final RegistryObject<Block> YAMAZAKURA_SIGN = BLOCKS.register("yamazakura_sign",
            () -> new StandingSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SIGN), HanamiWoodTypes.YAMAZAKURA));
    public static final RegistryObject<Block> YAMAZAKURA_WALL_SIGN = BLOCKS.register("yamazakura_wall_sign",
            () -> new WallSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WALL_SIGN), HanamiWoodTypes.YAMAZAKURA));
    static {
        ITEMS.register("yamazakura_sign", () -> new SignItem(new Item.Properties().stacksTo(16),
                YAMAZAKURA_SIGN.get(), YAMAZAKURA_WALL_SIGN.get()));
    }

    // ── 叶组 5 ──────────────────────────────────────────────────────────
    public static final RegistryObject<Block> YAMAZAKURA_LEAVES = HanamiBlockUtils.createBlock("yamazakura_leaves",
            () -> new YamazakuraLeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> YAMAZAKURA_LEAF_CARPET = HanamiBlockUtils.createBlock("yamazakura_leaf_carpet",
            () -> new org.violetmoon.quark.content.building.block.LeafCarpetBlock("yamazakura_leaf_carpet", YAMAZAKURA_LEAVES.get(), null));
    public static final RegistryObject<Block> YAMAZAKURA_SAPLING = HanamiBlockUtils.createBlock("yamazakura_sapling",
            () -> new SaplingBlock(new YamazakuraTreeGrower(), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
                    .noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));
    public static final RegistryObject<Block> POTTED_YAMAZAKURA_SAPLING = HanamiBlockUtils.createBlockNoItem("potted_yamazakura_sapling",
            () -> new FlowerPotBlock(YAMAZAKURA_SAPLING.get(), BlockBehaviour.Properties.of().instabreak().noOcclusion()));

    // ── Quark 兼容 4（袋装樱桃在末尾，照源码）─────────────────────────────
    public static final RegistryObject<Block> VERTICAL_YAMAZAKURA_PLANKS = HanamiBlockUtils.createCompatBlock("quark", "vertical_yamazakura_planks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> YAMAZAKURA_VERTICAL_SLAB = HanamiBlockUtils.createCompatBlock("quark", "yamazakura_vertical_slab",
            () -> new VerticalSlabBlock(YAMAZAKURA_PLANKS, BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)));
    public static final RegistryObject<Block> YAMAZAKURA_BOOKSHELF = HanamiBlockUtils.createCompatBlock("quark", "yamazakura_bookshelf",
            () -> new VariantBookshelfBlock("yamazakura", null, true, SoundType.WOOD));
    public static final RegistryObject<Block> YAMAZAKURA_LADDER = HanamiBlockUtils.createCompatBlock("quark", "yamazakura_ladder",
            () -> new VariantLadderBlock("yamazakura", null, BlockBehaviour.Properties.copy(Blocks.LADDER).noOcclusion(), true));

    // ── 箱 / 陷阱箱 2（宿主 Quark 范式）─────────────────────────────────
    public static final RegistryObject<Block> YAMAZAKURA_CHEST = BLOCKS.register("yamazakura_chest",
            () -> new FlowerChestBlock("yamazakura", () -> (net.minecraft.world.level.block.entity.BlockEntityType) HanamiBlockEntities.YAMAZAKURA_CHEST.get(),
                    YamazakuraChestBlockEntity::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> YAMAZAKURA_TRAPPED_CHEST = BLOCKS.register("yamazakura_trapped_chest",
            () -> new FlowerTrappedChestBlock("yamazakura", () -> (net.minecraft.world.level.block.entity.BlockEntityType) HanamiBlockEntities.YAMAZAKURA_TRAPPED_CHEST.get(),
                    YamazakuraTrappedChestBlockEntity::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD)));
    static {
        ITEMS.register("yamazakura_chest", () -> new FlowerChestItem(YAMAZAKURA_CHEST.get(),
                new Item.Properties(), () -> HanamiBlockEntities.YAMAZAKURA_CHEST.get()));
        ITEMS.register("yamazakura_trapped_chest", () -> new FlowerChestItem(YAMAZAKURA_TRAPPED_CHEST.get(),
                new Item.Properties(), () -> HanamiBlockEntities.YAMAZAKURA_TRAPPED_CHEST.get()));
    }

    // ── 樱桃叶（源码在箱子之后）──────────────────────────────────────────
    public static final RegistryObject<Block> CHERRY_YAMAZAKURA_LEAVES = HanamiBlockUtils.createBlock("cherry_yamazakura_leaves",
            () -> new CherryYamazakuraLeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES),
                    YAMAZAKURA_LEAVES.get(), () -> HanamiItems.YAMAZAKURA_CHERRIES.get()));

    // ── 蜂巢 1（仅装 Buzzier Bees 时注册，由 registerBeehive() 填充）────────
    public static RegistryObject<Block> YAMAZAKURA_BEEHIVE;

    // ── 其它 4 ──────────────────────────────────────────────────────────
    public static final RegistryObject<Block> AZALEA_BUSH = HanamiBlockUtils.createBlock("azalea_bush",
            () -> new AzaleaBushBlock(8, BlockBehaviour.Properties.copy(Blocks.POPPY)));
    public static final RegistryObject<Block> POTTED_AZALEA_BUSH = HanamiBlockUtils.createBlockNoItem("potted_azalea_bush",
            () -> new FlowerPotBlock(AZALEA_BUSH.get(), BlockBehaviour.Properties.of().instabreak().noOcclusion()));
    public static final RegistryObject<Block> BLACK_FOREST_GATEAU = HanamiBlockUtils.createBlockNoItem("black_forest_gateau",
            () -> new BlackForestGateauBlock(BlockBehaviour.Properties.copy(Blocks.CAKE)));
    public static final RegistryObject<Block> BLOMB = HanamiBlockUtils.createBlock("blomb",
            () -> new BlombBlock(BlockBehaviour.Properties.copy(Blocks.TNT)));

    // ── 袋装樱桃（源码最后）─────────────────────────────────────────────
    public static final RegistryObject<Block> YAMAZAKURA_CHERRY_SACK = HanamiBlockUtils.createCompatBlock("quark", "yamazakura_cherry_sack",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F).sound(SoundType.WOOL)));

    /** 与丝柏/花田/EM 一致：仅在装有 Buzzier Bees 时注册蜂箱方块与物品。 */
    public static void registerBeehive() {
        if (net.minecraftforge.fml.ModList.get().isLoaded("buzzier_bees")) {
            YAMAZAKURA_BEEHIVE = HanamiBlockUtils.createCompatBlock("buzzier_bees", "yamazakura_beehive",
                    () -> new FlowerBeehiveBlock(YamazakuraBeehiveBlockEntity::new, BlockBehaviour.Properties.copy(Blocks.BEEHIVE)));
        }
    }

    /** 花盆必须登记进原版花盆方块，否则盆栽放下后变成"空盆"。在 commonSetup 里调用。 */
    public static void registerFlowerPots() {
        for (RegistryObject<Block> block : BLOCKS.getEntries()) {
            if (block.get() instanceof FlowerPotBlock flowerPot) {
                ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(
                        java.util.Objects.requireNonNull(ForgeRegistries.BLOCKS.getKey(flowerPot.getContent())), block);
            }
        }
    }
}
