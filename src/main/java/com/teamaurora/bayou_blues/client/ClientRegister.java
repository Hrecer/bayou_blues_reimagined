package com.teamaurora.bayou_blues.client;

import com.teamaurora.bayou_blues.client.particle.TwigParticle;
import com.teamaurora.bayou_blues.client.renderer.boat.FlowerBoatRenderer;
import com.teamaurora.bayou_blues.client.renderer.entity.living.ScreecherRenderer;
import com.teamaurora.bayou_blues.common.block.LeafCarpetBlock;
import com.teamaurora.bayou_blues.common.block.WoodPostBlock;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.bayou_blues.core.registry.*;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.violetmoon.quark.content.building.block.HedgeBlock;
import org.violetmoon.zeta.client.AlikeColorHandler;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = BayouBlues.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientRegister {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            setupRenderLayers();
            Sheets.addWoodType(BayouBluesWoodTypes.CYPRESS);
            // ── 花田（原 Abundance，已并入）──
            Sheets.addWoodType(FlowerWoodTypes.JACARANDA);
            Sheets.addWoodType(FlowerWoodTypes.REDBUD);
            setupFlowerRenderLayers();
        });
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(BayouBluesParticles.TWIG.get(), TwigParticle.Factory::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BayouBluesEntities.CYPRESS_BOAT.get(),
                ctx -> new FlowerBoatRenderer<>(ctx, BayouBlues.location("textures/entity/boat/cypress.png")));
        BlockEntityRenderers.register(BayouBluesBlockEntities.CYPRESS_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, false));
        BlockEntityRenderers.register(BayouBluesBlockEntities.CYPRESS_TRAPPED_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, true));

        // ── 花田（原 Abundance，已并入）──
        event.registerEntityRenderer(FlowerEntities.JACARANDA_BOAT.get(),
                ctx -> new FlowerBoatRenderer(ctx, BayouBlues.location("textures/entity/boat/jacaranda.png")));
        event.registerEntityRenderer(FlowerEntities.REDBUD_BOAT.get(),
                ctx -> new FlowerBoatRenderer(ctx, BayouBlues.location("textures/entity/boat/redbud.png")));
        event.registerEntityRenderer(FlowerEntities.SCREECHER.get(), ScreecherRenderer::new);

        BlockEntityRenderers.register(FlowerBlockEntities.JACARANDA_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, false));
        BlockEntityRenderers.register(FlowerBlockEntities.JACARANDA_TRAPPED_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, true));
        BlockEntityRenderers.register(FlowerBlockEntities.REDBUD_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, false));
        BlockEntityRenderers.register(FlowerBlockEntities.REDBUD_TRAPPED_CHEST.get(), ctx -> new ChestSkinRenderer(ctx, true));
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        BlockColors blockColors = event.getBlockColors();
        blockColors.register((state, level, pos, tintIndex) -> level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(),
                BayouBluesBlocks.CYPRESS_LEAVES.get(),
                BayouBluesBlocks.HANGING_CYPRESS_LEAVES.get(),
                BayouBluesBlocks.CYPRESS_LEAF_CARPET.get());

        if (BayouBluesBlocks.CYPRESS_HEDGE != null) {
            blockColors.register(new AlikeColorHandler((HedgeBlock) BayouBluesBlocks.CYPRESS_HEDGE.get(), b -> ((HedgeBlock) b).getLeaf()),
                    BayouBluesBlocks.CYPRESS_HEDGE.get());
        }

        blockColors.register((state, level, pos, tintIndex) -> level != null && pos != null ? 2129968 : 7455580,
                BayouBluesBlocks.BLUE_LILY.get(),
                BayouBluesBlocks.LIGHT_GRAY_LILY.get(),
                BayouBluesBlocks.CYAN_LILY.get(),
                BayouBluesBlocks.LIGHT_BLUE_LILY.get(),
                BayouBluesBlocks.MAGENTA_LILY.get(),
                BayouBluesBlocks.PINK_LILY.get(),
                BayouBluesBlocks.PURPLE_LILY.get(),
                BayouBluesBlocks.WHITE_LILY.get());

        blockColors.register((state, level, pos, tintIndex) -> {
            if (level != null && pos != null) {
                BlockPos targetPos = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                return BiomeColors.getAverageGrassColor(level, targetPos);
            }
            return GrassColor.get(0.5D, 1.0D);
        }, BayouBluesBlocks.GIANT_FERN.get());

        // ── 花田（原 Abundance，已并入）──
        // 紫荆三态树叶/地毯/树篱随生物群系树叶色染色
        blockColors.register(
                (state, level, pos, tintIndex) -> level != null && pos != null
                        ? blendColors(REDBUD_COLOR, BiomeColors.getAverageFoliageColor(level, pos), 0.5F)
                        : REDBUD_COLOR,
                flowerRedbudTintedBlocks());
        // 热带 4 方块：不注册的话灰阶贴图会渲染成纯白/灰
        blockColors.register(
                (state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(),
                flowerTropicalFoliageBlocks());
        blockColors.register(
                (state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor(),
                flowerTropicalGrassBlocks());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColors itemColors = event.getItemColors();
        itemColors.register((stack, tintIndex) -> FoliageColor.getDefaultColor(),
                BayouBluesBlocks.CYPRESS_LEAVES.get(),
                BayouBluesBlocks.HANGING_CYPRESS_LEAVES.get(),
                BayouBluesBlocks.CYPRESS_LEAF_CARPET.get());

        if (BayouBluesBlocks.CYPRESS_HEDGE != null) {
            itemColors.register(new AlikeColorHandler(BayouBluesBlocks.CYPRESS_HEDGE.get().asItem(), b -> ((HedgeBlock) b).getLeaf()),
                    BayouBluesBlocks.CYPRESS_HEDGE.get());
        }

        itemColors.register((stack, tintIndex) -> GrassColor.get(0.5D, 1.0D),
                BayouBluesBlocks.GIANT_FERN.get());

        // ── 花田（原 Abundance，已并入）──
        itemColors.register((stack, tintIndex) -> REDBUD_COLOR, flowerRedbudTintedBlocks());
        // 只染 layer0。thunbergia_vine 的物品模型有 layer1（金色花 overlay），
        // ItemModelGenerator 会给它 tintIndex=1；不排除的话花会被一起染绿。
        itemColors.register(
                (stack, tintIndex) -> tintIndex == 0 ? FoliageColor.getDefaultColor() : -1,
                flowerTropicalFoliageBlocks());
        itemColors.register(
                (stack, tintIndex) -> tintIndex == 0 ? GrassColor.getDefaultColor() : -1,
                flowerTropicalGrassBlocks());
    }

    // ── 花田渲染辅助（原 Abundance ClientRegister）────────────────────

    /** 紫荆基色 11330386（0xACE352，青柠绿）。树叶/地毯/树篱三态都用它，与生物群系树叶色 1:1 混合。 */
    private static final int REDBUD_COLOR = 11330386;

    private static int blendColors(int color1, int color2, float biasTowards1) {
        int r1 = (color1 & 0xFF0000) >>> 16;
        int g1 = (color1 & 0xFF00) >>> 8;
        int b1 = color1 & 0xFF;
        int r2 = (color2 & 0xFF0000) >>> 16;
        int g2 = (color2 & 0xFF00) >>> 8;
        int b2 = color2 & 0xFF;
        float biasTowards2 = 1.0F - biasTowards1;
        int r3 = Math.round(r1 * biasTowards1 + r2 * biasTowards2);
        int g3 = Math.round(g1 * biasTowards1 + g2 * biasTowards2);
        int b3 = Math.round(b1 * biasTowards1 + b2 * biasTowards2);
        return (r3 << 16) + (g3 << 8) + b3;
    }

    private static Block[] flowerRedbudTintedBlocks() {
        // 9 个方块跨 P2（树叶）与 P3（地毯/树篱）两个注册器，统一按注册名从 BLOCKS 里查。
        List<Block> blocks = new ArrayList<>();
        for (var entry : FlowerBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            if (path.endsWith("redbud_leaves")
                    || path.endsWith("redbud_leaf_carpet")
                    || path.endsWith("redbud_hedge")) {
                blocks.add(entry.get());
            }
        }
        return blocks.toArray(new Block[0]);
    }

    /** 通贝里藤/丛林树叶：底色层走群系树叶色（上游 P11 同配置）。 */
    private static Block[] flowerTropicalFoliageBlocks() {
        return new Block[]{
                FlowerBlocks.get("thunbergia_vine").get(),
                FlowerBlocks.get("thunbergia_jungle_leaves").get()
        };
    }

    /** 热带草/蕨：走群系草色（上游 P11 同配置）。 */
    private static Block[] flowerTropicalGrassBlocks() {
        return new Block[]{
                FlowerBlocks.get("tropical_grass").get(),
                FlowerBlocks.get("tropical_fern").get()
        };
    }

    @SuppressWarnings("removal")
    public static void setupRenderLayers() {
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.HANGING_CYPRESS_LEAVES.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_SAPLING.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_CYPRESS_SAPLING.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_LEAF_CARPET.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_KNEE.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.LARGE_CYPRESS_KNEE.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.STRIPPED_CYPRESS_KNEE.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.STRIPPED_LARGE_CYPRESS_KNEE.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.WATER_IRIS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_BRANCH.get(), RenderType.cutout());
        if (BayouBluesBlocks.CYPRESS_LADDER != null) {
            ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_LADDER.get(), RenderType.cutout());
        }
        if (BayouBluesBlocks.CYPRESS_POST != null) {
            ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_POST.get(), RenderType.cutout());
        }
        if (BayouBluesBlocks.STRIPPED_CYPRESS_POST != null) {
            ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.STRIPPED_CYPRESS_POST.get(), RenderType.cutout());
        }
        if (BayouBluesBlocks.CYPRESS_HEDGE != null) {
            ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYPRESS_HEDGE.get(), RenderType.cutout());
        }
        if (BayouBluesBlocks.ALGAE_THATCH_VERTICAL_SLAB != null) {
            ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.ALGAE_THATCH_VERTICAL_SLAB.get(), RenderType.cutout());
        }
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.ALGAE.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.ALGAE_THATCH.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.ALGAE_THATCH_SLAB.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.ALGAE_THATCH_STAIRS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.BEARD_MOSS_BLOCK.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.BEARD_MOSS.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.BLUE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.LIGHT_GRAY_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.CYAN_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.LIGHT_BLUE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.MAGENTA_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.PINK_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.PURPLE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.WHITE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_BLUE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_LIGHT_GRAY_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_CYAN_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_LIGHT_BLUE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_MAGENTA_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_PINK_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_PURPLE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.POTTED_WHITE_LILY.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocks.GIANT_FERN.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.KINDLING.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.KINDLING_SLAB.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.KINDLING_STAIRS.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.KINDLING_VERTICAL_SLAB.get(), RenderType.cutoutMipped());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.SAGUARO_SPROUT.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.POTTED_SAGUARO_SPROUT.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(BayouBluesBlocksBadlands.SAGUARO_FLOWER.get(), RenderType.cutout());
    }

    /**
     * 花田方块渲染层（原 Abundance ClientRegister#setupRenderLayers）。
     * 按类型判断，新增同类方块自动生效；遍历 FlowerBlocks 独立注册器，不影响主模组列表。
     */
    @SuppressWarnings("removal")
    private static void setupFlowerRenderLayers() {
        for (var entry : FlowerBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            String path = entry.getId().getPath();

            // 树叶：三态都用 cutoutMipped（原版树叶规则）
            if (path.endsWith("_leaves")) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutoutMipped());
                continue;
            }

            // 优先按类型判断（新增同类方块自动生效，不会漏）：
            //   普通树叶毯已复用 Quark LeafCarpetBlock；花瓣地毯仍为主模组自有 LeafCarpetBlock
            //   （BlossomCarpetBlock 继承之）。两者及其子类、所有花/植物/树苗/盆栽/
            //   门/活板门/梯子/木柱/树篱/告示牌 的模型都带透明像素，
            //   不设 cutout 时透明区域会被渲染成黑色（1.20.1 默认 solid）。
            if (block instanceof org.violetmoon.quark.content.building.block.LeafCarpetBlock
                    || block instanceof LeafCarpetBlock
                    || block instanceof BushBlock
                    || block instanceof DoorBlock
                    || block instanceof TrapDoorBlock
                    || block instanceof LadderBlock
                    || block instanceof StandingSignBlock
                    || block instanceof WallSignBlock
                    || block instanceof WoodPostBlock
                    || block instanceof HedgeBlock
                    || block instanceof VineBlock) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
                continue;
            }

            // 名字兜底：覆盖上面类型判断遗漏的情况
            if (path.startsWith("potted_") || path.endsWith("_leaf_carpet")
                    || path.endsWith("_blossom_carpet") || path.endsWith("_hedge")) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
        }
    }
}
