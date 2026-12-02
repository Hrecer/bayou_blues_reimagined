package com.teamaurora.fruitful.core.registry;

import com.teamaurora.fruitful.common.block.FruitLeavesBlock;
import com.teamaurora.fruitful.common.block.FruitfulHedgeBlock;
import com.teamaurora.fruitful.common.block.FruitfulLeafCarpetBlock;
import com.teamaurora.fruitful.common.block.OakBlossomBlock;
import com.teamaurora.fruitful.common.block.OakFlowerLeavesBlock;
import com.teamaurora.fruitful.common.block.trees.FloweringOakTree;
import com.teamaurora.fruitful.core.Fruitful;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class FruitfulBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Fruitful.MODID);
    public static final DeferredRegister<Item> ITEMS = FruitfulItems.ITEMS;

    public static final class Properties {
        // Leaves mirror vanilla oak leaves (same map colour family as the old GREEN material colour,
        // biome tint restored in the client registration). ignitedByLava lets them burn like oak.
        public static final BlockBehaviour.Properties FLOWERING_OAK_LEAVES = BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT).strength(0.2F).randomTicks().sound(SoundType.GRASS).noOcclusion()
                .isValidSpawn((state, level, pos, entity) -> entity == EntityType.OCELOT || entity == EntityType.PARROT)
                .isSuffocating(Properties::never).isViewBlocking(Properties::never)
                .ignitedByLava().pushReaction(PushReaction.DESTROY)
                // Vanilla leaves opt out of redstone conduction (Blocks.leaves() helper); without this
                // the full collision box would let leaves carry redstone signal unlike vanilla.
                .isRedstoneConductor(Properties::never);

        public static final BlockBehaviour.Properties FLOWERING_OAK_SAPLING = BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY);

        private static boolean never(net.minecraft.world.level.block.state.BlockState state,
                                     net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return false;
        }
    }

    public static final RegistryObject<Block> FLOWERING_OAK_LEAVES = registerBlock("flowering_oak_leaves",
            () -> new OakFlowerLeavesBlock(Properties.FLOWERING_OAK_LEAVES));
    public static final RegistryObject<Block> BUDDING_OAK_LEAVES = registerBlock("budding_oak_leaves",
            () -> new OakFlowerLeavesBlock(Properties.FLOWERING_OAK_LEAVES));
    public static final RegistryObject<Block> BLOSSOMING_OAK_LEAVES = registerBlock("blossoming_oak_leaves",
            () -> new OakBlossomBlock(Properties.FLOWERING_OAK_LEAVES));
    public static final RegistryObject<Block> APPLE_OAK_LEAVES = registerBlock("apple_oak_leaves",
            () -> new FruitLeavesBlock(Properties.FLOWERING_OAK_LEAVES, BUDDING_OAK_LEAVES, () -> Items.APPLE));

    public static final RegistryObject<Block> FLOWERING_OAK_LEAF_CARPET = registerBlock("flowering_oak_leaf_carpet",
            () -> new FruitfulLeafCarpetBlock("flowering_oak_leaf_carpet", FLOWERING_OAK_LEAVES.get(), null, 60, 30));
    public static final RegistryObject<Block> BUDDING_OAK_LEAF_CARPET = registerBlock("budding_oak_leaf_carpet",
            () -> new FruitfulLeafCarpetBlock("budding_oak_leaf_carpet", BUDDING_OAK_LEAVES.get(), null, 60, 30));
    public static final RegistryObject<Block> BLOSSOMING_OAK_LEAF_CARPET = registerBlock("blossoming_oak_leaf_carpet",
            () -> new FruitfulLeafCarpetBlock("blossoming_oak_leaf_carpet", BLOSSOMING_OAK_LEAVES.get(), null, 60, 30));
    public static final RegistryObject<Block> APPLE_OAK_LEAF_CARPET = registerBlock("apple_oak_leaf_carpet",
            () -> new FruitfulLeafCarpetBlock("apple_oak_leaf_carpet", APPLE_OAK_LEAVES.get(), null, 60, 30));

    public static final RegistryObject<Block> FLOWERING_OAK_HEDGE = registerBlock("flowering_oak_hedge",
            () -> new FruitfulHedgeBlock("flowering_oak_hedge", null, Blocks.OAK_FENCE, FLOWERING_OAK_LEAVES.get(), 20, 5));
    public static final RegistryObject<Block> BUDDING_OAK_HEDGE = registerBlock("budding_oak_hedge",
            () -> new FruitfulHedgeBlock("budding_oak_hedge", null, Blocks.OAK_FENCE, BUDDING_OAK_LEAVES.get(), 20, 5));
    public static final RegistryObject<Block> BLOSSOMING_OAK_HEDGE = registerBlock("blossoming_oak_hedge",
            () -> new FruitfulHedgeBlock("blossoming_oak_hedge", null, Blocks.OAK_FENCE, BLOSSOMING_OAK_LEAVES.get(), 20, 5));
    public static final RegistryObject<Block> APPLE_OAK_HEDGE = registerBlock("apple_oak_hedge",
            () -> new FruitfulHedgeBlock("apple_oak_hedge", null, Blocks.OAK_FENCE, APPLE_OAK_LEAVES.get(), 20, 5));

    public static final RegistryObject<Block> FLOWERING_OAK_SAPLING = registerBlock("flowering_oak_sapling",
            () -> new SaplingBlock(new FloweringOakTree(), Properties.FLOWERING_OAK_SAPLING));
    public static final RegistryObject<Block> POTTED_FLOWERING_OAK_SAPLING = BLOCKS.register("potted_flowering_oak_sapling",
            () -> new FlowerPotBlock(FLOWERING_OAK_SAPLING.get(),
                    BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY)));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
