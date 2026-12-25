package com.teamaurora.enhanced_mushrooms.core.other;

import com.teamaurora.bayou_blues.common.util.ModUtil;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import com.teamaurora.enhanced_mushrooms.integration.farmers_delight.EMFDCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.registries.ForgeRegistries;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.zeta.registry.RenderLayerRegistry;
import org.violetmoon.zeta.util.handler.ToolInteractionHandler;

import java.util.function.Supplier;

public class EMCompat {

    public static void registerCompat() {
        registerFlammables();
        registerPostRenderLayer();
        registerPostAxeStrip();
        EMFDCompat.registerCabinetBlockEntity();
    }

    public static Block quarkGlowShroomStem() {
        Block stem = ForgeRegistries.BLOCKS.getValue(ResourceLocation.fromNamespaceAndPath("quark", "glow_shroom_stem"));
        if (stem == null || stem == Blocks.AIR) {
            throw new IllegalStateException("Missing required block quark:glow_shroom_stem");
        }
        return stem;
    }

    public static Item quarkGlowShroomStemItem() {
        return quarkGlowShroomStem().asItem();
    }

    private static void registerPostRenderLayer() {
        for (PostPair pair : POSTS) {
            Quark.ZETA.renderLayerRegistry.put(pair.post().get(), RenderLayerRegistry.Layer.CUTOUT);
            Quark.ZETA.renderLayerRegistry.put(pair.stripped().get(), RenderLayerRegistry.Layer.CUTOUT);
        }
    }

    private static void registerPostAxeStrip() {
        for (PostPair pair : POSTS) {
            ToolInteractionHandler.registerInteraction(ToolActions.AXE_STRIP, pair.post().get(), pair.stripped().get());
        }
    }

    private static void registerFlammables() {
        woodFlammables(EMBlocks.MUSHROOM_STEM, EMBlocks.MUSHROOM_HYPHAE, EMBlocks.STRIPPED_MUSHROOM_STEM, EMBlocks.STRIPPED_MUSHROOM_HYPHAE,
                EMBlocks.MUSHROOM_PLANKS, EMBlocks.MUSHROOM_STAIRS, EMBlocks.MUSHROOM_SLAB, EMBlocks.MUSHROOM_FENCE, EMBlocks.MUSHROOM_FENCE_GATE,
                EMBlocks.MUSHROOM_BEEHIVE, EMBlocks.MUSHROOM_BOARDS, EMBlocks.MUSHROOM_BOOKSHELF,
                EMBlocks.VERTICAL_MUSHROOM_PLANKS, EMBlocks.MUSHROOM_VERTICAL_SLAB, EMBlocks.MUSHROOM_POST, EMBlocks.STRIPPED_MUSHROOM_POST);

        woodFlammables(EMBlocks.BROWN_MUSHROOM_STEM, EMBlocks.BROWN_MUSHROOM_HYPHAE, EMBlocks.STRIPPED_BROWN_MUSHROOM_STEM, EMBlocks.STRIPPED_BROWN_MUSHROOM_HYPHAE,
                EMBlocks.BROWN_MUSHROOM_PLANKS, EMBlocks.BROWN_MUSHROOM_STAIRS, EMBlocks.BROWN_MUSHROOM_SLAB, EMBlocks.BROWN_MUSHROOM_FENCE, EMBlocks.BROWN_MUSHROOM_FENCE_GATE,
                EMBlocks.BROWN_MUSHROOM_BEEHIVE, null, EMBlocks.BROWN_MUSHROOM_BOOKSHELF,
                EMBlocks.VERTICAL_BROWN_MUSHROOM_PLANKS, EMBlocks.BROWN_MUSHROOM_VERTICAL_SLAB, EMBlocks.BROWN_MUSHROOM_POST, EMBlocks.STRIPPED_BROWN_MUSHROOM_POST);

        woodFlammables(EMCompat::quarkGlowShroomStem, EMBlocks.GLOWSHROOM_HYPHAE, EMBlocks.STRIPPED_GLOWSHROOM_STEM, EMBlocks.STRIPPED_GLOWSHROOM_HYPHAE,
                EMBlocks.GLOWSHROOM_PLANKS, EMBlocks.GLOWSHROOM_STAIRS, EMBlocks.GLOWSHROOM_SLAB, EMBlocks.GLOWSHROOM_FENCE, EMBlocks.GLOWSHROOM_FENCE_GATE,
                EMBlocks.GLOWSHROOM_BEEHIVE, null, EMBlocks.GLOWSHROOM_BOOKSHELF,
                EMBlocks.VERTICAL_GLOWSHROOM_PLANKS, EMBlocks.GLOWSHROOM_VERTICAL_SLAB, EMBlocks.GLOWSHROOM_POST, EMBlocks.STRIPPED_GLOWSHROOM_POST);
    }

    private static void woodFlammables(Supplier<Block> stem, Supplier<Block> hyphae, Supplier<Block> strippedStem, Supplier<Block> strippedHyphae,
                                       Supplier<Block> planks, Supplier<Block> stairs, Supplier<Block> slab, Supplier<Block> fence, Supplier<Block> fenceGate,
                                       Supplier<Block> beehive, Supplier<Block> boards, Supplier<Block> bookshelf,
                                       Supplier<Block> verticalPlanks, Supplier<Block> verticalSlab, Supplier<Block> post, Supplier<Block> strippedPost) {
        ModUtil.registerFlammable(stem.get(), 5, 5);
        ModUtil.registerFlammable(hyphae.get(), 5, 5);
        ModUtil.registerFlammable(strippedStem.get(), 5, 5);
        ModUtil.registerFlammable(strippedHyphae.get(), 5, 5);

        ModUtil.registerFlammable(planks.get(), 5, 20);
        ModUtil.registerFlammable(stairs.get(), 5, 20);
        ModUtil.registerFlammable(slab.get(), 5, 20);
        ModUtil.registerFlammable(fence.get(), 5, 20);
        ModUtil.registerFlammable(fenceGate.get(), 5, 20);
        if (beehive != null) {
            ModUtil.registerFlammable(beehive.get(), 5, 20);
        }
        if (boards != null) {
            ModUtil.registerFlammable(boards.get(), 5, 20);
        }
        ModUtil.registerFlammable(bookshelf.get(), 30, 20);

        ModUtil.registerFlammable(verticalPlanks.get(), 5, 20);
        ModUtil.registerFlammable(verticalSlab.get(), 5, 5);
        ModUtil.registerFlammable(post.get(), 5, 20);
        ModUtil.registerFlammable(strippedPost.get(), 5, 20);
    }

    private record PostPair(Supplier<Block> post, Supplier<Block> stripped) {}

    private static final PostPair[] POSTS = {
            new PostPair(EMBlocks.MUSHROOM_POST, EMBlocks.STRIPPED_MUSHROOM_POST),
            new PostPair(EMBlocks.BROWN_MUSHROOM_POST, EMBlocks.STRIPPED_BROWN_MUSHROOM_POST),
            new PostPair(EMBlocks.GLOWSHROOM_POST, EMBlocks.STRIPPED_GLOWSHROOM_POST)
    };
}
