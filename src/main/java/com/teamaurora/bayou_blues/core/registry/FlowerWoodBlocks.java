package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.FloweringLogBlock;
import com.teamaurora.bayou_blues.common.block.FloweringWoodBlock;
import com.teamaurora.bayou_blues.common.block.StrippablePillarBlock;
import com.teamaurora.bayou_blues.common.block.trees.BlueJacarandaTree;
import com.teamaurora.bayou_blues.common.block.trees.FloweringRedbudTree;
import com.teamaurora.bayou_blues.common.block.trees.JacarandaTree;
import com.teamaurora.bayou_blues.common.block.trees.RedbudTree;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * 两套木材（jacaranda / redbud）的 P2 方块。
 *
 * <p>本类只登记 P2 的 40 个方块：原木/木/去皮、板材五件套、门/活板门/按钮/压力板、
 * 三态树叶、树苗与盆栽、开花紫荆原木/木/树苗。Quark 木制品、告示牌、箱子、蜂箱、
 * 地毯、木柱、梯子属 P3。
 */
public final class FlowerWoodBlocks {

    private FlowerWoodBlocks() {}

    /** 供 P3 引用：注册期登记下来的方块，按名字查。 */
    private static final java.util.Map<String, RegistryObject<Block>> REGISTERED = new java.util.HashMap<>();

    public static RegistryObject<Block> get(String name) {
        RegistryObject<Block> obj = REGISTERED.get(name);
        if (obj == null) throw new IllegalStateException("Unknown wood block: " + name);
        return obj;
    }

    /** 在 {@link FlowerBlocks#registerWood()} 里调用一次。 */
    static void register() {
        registerSet("jacaranda", FlowerWoodTypes.JACARANDA, FlowerWoodTypes.JACARANDA_BLOCK_SET, new JacarandaTree(), false);
        registerSet("redbud", FlowerWoodTypes.REDBUD, FlowerWoodTypes.REDBUD_BLOCK_SET, new RedbudTree(), true);
    }

    private static void registerSet(String wood, WoodType woodType, BlockSetType blockSet, AbstractTreeGrower treeGrower, boolean redbud) {
        // ── 去皮 ──────────────────────────────────────────────────────────
        RegistryObject<Block> strippedLog = createFuel("stripped_" + wood + "_log",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG)), 300);
        RegistryObject<Block> strippedWood = createFuel("stripped_" + wood + "_wood",
                () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_WOOD)), 300);

        // ── 原木 / 木 ─────────────────────────────────────────────────────
        RegistryObject<Block> log = createFuel(wood + "_log",
                () -> new StrippablePillarBlock(strippedLog, BlockBehaviour.Properties.copy(Blocks.OAK_LOG)), 300);
        RegistryObject<Block> woodBlock = createFuel(wood + "_wood",
                () -> new StrippablePillarBlock(strippedWood, BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)), 300);

        // ── 板材五件套 ────────────────────────────────────────────────────
        RegistryObject<Block> planks = createFuel(wood + "_planks",
                () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)), 300);
        createFuel(wood + "_slab",
                () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)), 150);
        createFuel(wood + "_stairs",
                () -> new StairBlock(planks.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS)), 300);
        createFuel(wood + "_fence",
                () -> new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)), 300);
        createFuel(wood + "_fence_gate",
                () -> new FenceGateBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE), woodType), 300);

        // ── 红石元件 ──────────────────────────────────────────────────────
        create(wood + "_pressure_plate",
                () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, BlockBehaviour.Properties.copy(Blocks.OAK_PRESSURE_PLATE), blockSet));
        create(wood + "_button",
                () -> new ButtonBlock(BlockBehaviour.Properties.copy(Blocks.OAK_BUTTON), blockSet, 30, true));
        create(wood + "_door",
                () -> new DoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_DOOR).noOcclusion(), blockSet));
        create(wood + "_trapdoor",
                () -> new TrapDoorBlock(BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR).noOcclusion(), blockSet));

        // ── 树叶三态 ──────────────────────────────────────────────────────
        create(wood + "_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
        create("budding_" + wood + "_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
        create("flowering_" + wood + "_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));

        // ── 树苗 + 盆栽 ───────────────────────────────────────────────────
        RegistryObject<Block> sapling = create(wood + "_sapling",
                () -> new SaplingBlock(treeGrower, BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));
        createNoItem("potted_" + wood + "_sapling",
                () -> new FlowerPotBlock(sapling.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OAK_SAPLING)));

        // ── 蓝花楹变种（P11）：蓝色树叶三态 + 独立树苗 ─────────────────────
        // 树干/木板等全部复用蓝花楹本体，这里只有树叶和树苗是新的。
        if (!redbud) {
            create("blue_jacaranda_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
            create("budding_blue_jacaranda_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
            create("flowering_blue_jacaranda_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
            RegistryObject<Block> blueSapling = create("blue_jacaranda_sapling",
                    () -> new SaplingBlock(new BlueJacarandaTree(), BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));
            createNoItem("potted_blue_jacaranda_sapling",
                    () -> new FlowerPotBlock(blueSapling.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OAK_SAPLING)));
        }

        // ── 紫荆专属：开花原木 / 木 / 树苗 ─────────────────────────────────
        if (redbud) {
            createFuel("flowering_redbud_log",
                    () -> new FloweringLogBlock(log, strippedLog, BlockBehaviour.Properties.copy(Blocks.OAK_LOG)), 300);
            createFuel("flowering_redbud_wood",
                    () -> new FloweringWoodBlock(woodBlock, strippedWood, BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)), 300);
            RegistryObject<Block> floweringSapling = create("flowering_redbud_sapling",
                    () -> new SaplingBlock(new FloweringRedbudTree(), BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));
            createNoItem("potted_flowering_redbud_sapling",
                    () -> new FlowerPotBlock(floweringSapling.get(), BlockBehaviour.Properties.copy(Blocks.POTTED_OAK_SAPLING)));
        }
    }

    private static RegistryObject<Block> create(String name, Supplier<? extends Block> supplier) {
        RegistryObject<Block> block = FlowerBlocks.createBlock(name, supplier);
        REGISTERED.put(name, block);
        return block;
    }

    private static RegistryObject<Block> createNoItem(String name, Supplier<? extends Block> supplier) {
        RegistryObject<Block> block = FlowerBlocks.createBlockNoItem(name, supplier);
        REGISTERED.put(name, block);
        return block;
    }

    private static RegistryObject<Block> createFuel(String name, Supplier<? extends Block> supplier, int burnTime) {
        RegistryObject<Block> block = FlowerBlocks.BLOCKS.register(name, supplier);
        REGISTERED.put(name, block);
        FlowerBlocks.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack itemStack, @Nullable RecipeType<?> recipeType) {
                return burnTime;
            }
        });
        return block;
    }
}
