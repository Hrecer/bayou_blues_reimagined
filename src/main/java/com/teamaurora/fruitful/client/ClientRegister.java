package com.teamaurora.fruitful.client;

import com.teamaurora.fruitful.core.Fruitful;
import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import com.teamaurora.fruitful.core.registry.FruitfulEntities;
import com.teamaurora.fruitful.core.registry.FruitfulItems;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

@Mod.EventBusSubscriber(modid = Fruitful.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientRegister {
    private static final List<RegistryObject<Block>> TINTED_BLOCKS = List.of(
            FruitfulBlocks.BUDDING_OAK_LEAVES,
            FruitfulBlocks.FLOWERING_OAK_LEAVES,
            FruitfulBlocks.BLOSSOMING_OAK_LEAVES,
            FruitfulBlocks.APPLE_OAK_LEAVES,
            FruitfulBlocks.BUDDING_OAK_LEAF_CARPET,
            FruitfulBlocks.FLOWERING_OAK_LEAF_CARPET,
            FruitfulBlocks.BLOSSOMING_OAK_LEAF_CARPET,
            FruitfulBlocks.APPLE_OAK_LEAF_CARPET,
            FruitfulBlocks.BUDDING_OAK_HEDGE,
            FruitfulBlocks.FLOWERING_OAK_HEDGE,
            FruitfulBlocks.BLOSSOMING_OAK_HEDGE,
            FruitfulBlocks.APPLE_OAK_HEDGE
    );

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ClientRegister::setupRenderLayer);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FruitfulEntities.FALLING_APPLE.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos)
                        : FoliageColor.getDefaultColor(),
                blocks().toArray(Block[]::new));
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> FoliageColor.getDefaultColor(),
                blocks().toArray(ItemLike[]::new));
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        var entries = event.getEntries();
        var visible = CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;

        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            // Anchor after Quark's own oak decorations (hedge / leaf carpet), which Quark places
            // right after vanilla oak leaves (HedgeBlock.java:68, LeafCarpetBlock.java:38).
            // Take whichever of the two sits last so the whole group follows both.
            ItemStack anchor = null;
            for (var entry : entries) {
                var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(entry.getKey().getItem());
                if (key != null && key.getNamespace().equals("quark")
                        && (key.getPath().equals("oak_hedge") || key.getPath().equals("oak_leaf_carpet"))) {
                    anchor = entry.getKey();
                }
            }
            if (anchor == null) {
                anchor = new ItemStack(Items.OAK_LEAVES);
            }

            // One line per form: leaves -> matching leaf carpet -> matching hedge.
            Block[][] forms = {
                    {FruitfulBlocks.FLOWERING_OAK_LEAVES.get(), FruitfulBlocks.FLOWERING_OAK_LEAF_CARPET.get(), FruitfulBlocks.FLOWERING_OAK_HEDGE.get()},
                    {FruitfulBlocks.BUDDING_OAK_LEAVES.get(), FruitfulBlocks.BUDDING_OAK_LEAF_CARPET.get(), FruitfulBlocks.BUDDING_OAK_HEDGE.get()},
                    {FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), FruitfulBlocks.BLOSSOMING_OAK_LEAF_CARPET.get(), FruitfulBlocks.BLOSSOMING_OAK_HEDGE.get()},
                    {FruitfulBlocks.APPLE_OAK_LEAVES.get(), FruitfulBlocks.APPLE_OAK_LEAF_CARPET.get(), FruitfulBlocks.APPLE_OAK_HEDGE.get()}
            };
            for (Block[] form : forms) {
                for (Block block : form) {
                    ItemStack stack = new ItemStack(block);
                    entries.putAfter(anchor, stack, visible);
                    anchor = stack;
                }
            }

            entries.putAfter(new ItemStack(Items.OAK_SAPLING),
                    new ItemStack(FruitfulBlocks.FLOWERING_OAK_SAPLING.get()), visible);
        }

        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            entries.putAfter(new ItemStack(Items.APPLE), new ItemStack(FruitfulItems.BAKED_APPLE.get()), visible);
        }
    }

    private static void setupRenderLayer() {
        List<RegistryObject<? extends Block>> cutout = List.of(
                FruitfulBlocks.APPLE_OAK_LEAVES,
                FruitfulBlocks.FLOWERING_OAK_LEAVES,
                FruitfulBlocks.BUDDING_OAK_LEAVES,
                FruitfulBlocks.BLOSSOMING_OAK_LEAVES,
                FruitfulBlocks.APPLE_OAK_LEAF_CARPET,
                FruitfulBlocks.FLOWERING_OAK_LEAF_CARPET,
                FruitfulBlocks.BUDDING_OAK_LEAF_CARPET,
                FruitfulBlocks.BLOSSOMING_OAK_LEAF_CARPET,
                FruitfulBlocks.APPLE_OAK_HEDGE,
                FruitfulBlocks.FLOWERING_OAK_HEDGE,
                FruitfulBlocks.BUDDING_OAK_HEDGE,
                FruitfulBlocks.BLOSSOMING_OAK_HEDGE,
                FruitfulBlocks.FLOWERING_OAK_SAPLING,
                FruitfulBlocks.POTTED_FLOWERING_OAK_SAPLING
        );
        cutout.forEach(block -> ItemBlockRenderTypes.setRenderLayer(block.get(), RenderType.cutoutMipped()));
    }

    private static List<Block> blocks() {
        return TINTED_BLOCKS.stream().map(RegistryObject::get).toList();
    }
}
