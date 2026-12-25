package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.common.block.FlowerBeehiveBlock;
import com.teamaurora.bayou_blues.common.block.FlowerChestBlock;
import com.teamaurora.bayou_blues.common.block.FlowerTrappedChestBlock;
import com.teamaurora.bayou_blues.common.block.WoodPostBlock;
import com.teamaurora.bayou_blues.common.item.FlowerChestItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.violetmoon.quark.content.building.block.HedgeBlock;
import org.violetmoon.quark.content.building.block.LeafCarpetBlock;
import org.violetmoon.quark.content.building.block.VariantBookshelfBlock;
import org.violetmoon.quark.content.building.block.VariantLadderBlock;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Quark 木制品单组件工厂（D11）。为每种木制品提供"注册一个方块 + 同名物品"的单组件方法，
 * 由三家 Quark 注册处（丝柏 {@code BayouBluesBlocksQuark}、花田 {@code FlowerCompatBlocks}、
 * 山樱 {@code HanamiBlocks}）逐行调用，消除重复的 {@code new SomeQuarkBlock(...)} 匿名 supplier 与物品注册脚手架。
 *
 * <p><b>只消除重复，不重排顺序、不改参数</b>：调用方保持原有逐行调用顺序，并把各自原始的
 * {@code burnTime}（非可燃组件传 {@code -1}）、木名、叶/板 supplier 原样传入。{@code burnTime <= 0}
 * 走普通 BlockItem，其余走统一可燃物品，均委托 {@link BlockFactory}。
 */
public final class QuarkWoodFactory {

    private QuarkWoodFactory() {}

    private static BlockBehaviour.Properties chestProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD);
    }

    public static RegistryObject<Block> bookshelf(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                  String name, String wood, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new VariantBookshelfBlock(wood, null, true, SoundType.WOOD), burnTime);
    }

    public static RegistryObject<Block> verticalPlanks(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                       String name, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)), burnTime);
    }

    public static RegistryObject<Block> verticalSlab(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                     String name, Supplier<Block> planks, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new VerticalSlabBlock(planks, BlockBehaviour.Properties.copy(Blocks.OAK_SLAB)), burnTime);
    }

    public static RegistryObject<Block> ladder(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                               String name, String wood, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new VariantLadderBlock(wood, null, BlockBehaviour.Properties.copy(Blocks.LADDER).noOcclusion(), true), burnTime);
    }

    /** {@code strippedBlock} 为 null 时注册"去皮木柱"（无底材），否则注册绑定该去皮木柱的普通木柱。 */
    public static RegistryObject<Block> post(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                             String name, Supplier<Block> strippedBlock, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> strippedBlock == null
                        ? new WoodPostBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE))
                        : new WoodPostBlock(strippedBlock, BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)),
                burnTime);
    }

    public static RegistryObject<Block> hedge(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                              String name, Supplier<Block> mainLeaves, Supplier<Block> leafColoring, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new HedgeBlock(name, null, mainLeaves.get(), leafColoring.get()), burnTime);
    }

    public static RegistryObject<Block> leafCarpet(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                   String name, Supplier<Block> leaves, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new LeafCarpetBlock(name, leaves.get(), null), burnTime);
    }

    /** 带可燃性/火势的树篱（含水时归零）；供需要自定义可燃参数的模块（Fruitful）复用，不改变下方通用版行为。 */
    public static RegistryObject<Block> hedge(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                              String name, Supplier<Block> fence, Supplier<Block> leaf,
                                              int flammability, int fireSpread, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new HedgeBlock(name, null, fence.get(), leaf.get()) {
                    @Override
                    public int getFlammabilityZeta(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                        return isWaterlogged(state) ? 0 : flammability;
                    }

                    @Override
                    public int getFireSpreadSpeedZeta(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                        return isWaterlogged(state) ? 0 : fireSpread;
                    }
                }, burnTime);
    }

    /** 带可燃性/火势的落叶地毯（含水时归零）；供需要自定义可燃参数的模块（Fruitful）复用。 */
    public static RegistryObject<Block> leafCarpet(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                   String name, Supplier<Block> leaves,
                                                   int flammability, int fireSpread, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new LeafCarpetBlock(name, leaves.get(), null) {
                    @Override
                    public int getFlammabilityZeta(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                        return isWaterlogged(state) ? 0 : flammability;
                    }

                    @Override
                    public int getFireSpreadSpeedZeta(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
                        return isWaterlogged(state) ? 0 : fireSpread;
                    }
                }, burnTime);
    }

    private static boolean isWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED);
    }

    public static RegistryObject<Block> chest(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                              String name, String wood, boolean trapped,
                                              Supplier<BlockEntityType<?>> beType,
                                              BiFunction<BlockPos, BlockState, BlockEntity> beFactory) {
        RegistryObject<Block> block = blocks.register(name, () -> trapped
                ? new FlowerTrappedChestBlock(wood, () -> (BlockEntityType) beType.get(), beFactory, chestProps())
                : new FlowerChestBlock(wood, () -> (BlockEntityType) beType.get(), beFactory, chestProps()));
        items.register(name, () -> new FlowerChestItem(block.get(), new Item.Properties(), beType));
        return block;
    }

    public static RegistryObject<Block> beehive(DeferredRegister<Block> blocks, DeferredRegister<Item> items,
                                                String name, BiFunction<BlockPos, BlockState, BlockEntity> beFactory, int burnTime) {
        return BlockFactory.fuel(blocks, items, name,
                () -> new FlowerBeehiveBlock(beFactory, BlockBehaviour.Properties.copy(Blocks.BEEHIVE)), burnTime);
    }
}
