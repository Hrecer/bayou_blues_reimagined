package com.teamaurora.fruitful.core.registry;

import com.teamaurora.bayou_blues.core.registry.QuarkWoodFactory;
import com.teamaurora.fruitful.common.block.FruitLeavesBlock;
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
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Fruitful.MOD_ID);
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

    public static final RegistryObject<Block> FLOWERING_OAK_LEAF_CARPET =
            QuarkWoodFactory.leafCarpet(BLOCKS, ITEMS, "flowering_oak_leaf_carpet", FLOWERING_OAK_LEAVES, 60, 30, -1);
    public static final RegistryObject<Block> BUDDING_OAK_LEAF_CARPET =
            QuarkWoodFactory.leafCarpet(BLOCKS, ITEMS, "budding_oak_leaf_carpet", BUDDING_OAK_LEAVES, 60, 30, -1);
    public static final RegistryObject<Block> BLOSSOMING_OAK_LEAF_CARPET =
            QuarkWoodFactory.leafCarpet(BLOCKS, ITEMS, "blossoming_oak_leaf_carpet", BLOSSOMING_OAK_LEAVES, 60, 30, -1);
    public static final RegistryObject<Block> APPLE_OAK_LEAF_CARPET =
            QuarkWoodFactory.leafCarpet(BLOCKS, ITEMS, "apple_oak_leaf_carpet", APPLE_OAK_LEAVES, 60, 30, -1);

    public static final RegistryObject<Block> FLOWERING_OAK_HEDGE =
            QuarkWoodFactory.hedge(BLOCKS, ITEMS, "flowering_oak_hedge", () -> Blocks.OAK_FENCE, FLOWERING_OAK_LEAVES, 20, 5, -1);
    public static final RegistryObject<Block> BUDDING_OAK_HEDGE =
            QuarkWoodFactory.hedge(BLOCKS, ITEMS, "budding_oak_hedge", () -> Blocks.OAK_FENCE, BUDDING_OAK_LEAVES, 20, 5, -1);
    public static final RegistryObject<Block> BLOSSOMING_OAK_HEDGE =
            QuarkWoodFactory.hedge(BLOCKS, ITEMS, "blossoming_oak_hedge", () -> Blocks.OAK_FENCE, BLOSSOMING_OAK_LEAVES, 20, 5, -1);
    public static final RegistryObject<Block> APPLE_OAK_HEDGE =
            QuarkWoodFactory.hedge(BLOCKS, ITEMS, "apple_oak_hedge", () -> Blocks.OAK_FENCE, APPLE_OAK_LEAVES, 20, 5, -1);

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
