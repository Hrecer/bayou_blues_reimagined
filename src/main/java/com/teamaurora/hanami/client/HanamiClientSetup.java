package com.teamaurora.hanami.client;

import com.teamaurora.bayou_blues.client.renderer.boat.FlowerBoatRenderer;
import com.teamaurora.hanami.client.model.YamazakuraBlossomModel;
import com.teamaurora.hanami.client.particle.BlossomParticle;
import com.teamaurora.hanami.client.particle.BlossomPetalParticle;
import com.teamaurora.hanami.client.render.entity.BlombRenderer;
import com.teamaurora.hanami.client.render.entity.ThrownYamazakuraBlossomRender;
import com.teamaurora.hanami.client.render.entity.YamazakuraBlossomRender;
import com.teamaurora.hanami.client.render.entity.YamazakuraItemEntityRenderer;
import com.teamaurora.hanami.core.Hanami;
import com.teamaurora.hanami.core.registry.HanamiBlockEntities;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiParticles;
import com.teamaurora.hanami.core.registry.HanamiWoodTypes;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.violetmoon.quark.content.building.client.render.be.VariantChestRenderer;

/**
 * 客户端注册：箱子渲染器、8 个 cutoutMipped 方块、告示牌木种图集、
 * 实体渲染器/模型层与粒子 provider。
 *
 * <p>合并后：箱子走 Quark {@link VariantChestRenderer}（贴图 quark_variant_chests/yamazakura），
 * 船走泛型化宿主 {@link FlowerBoatRenderer}（贴图 bayou_blues:textures/entity/boat/yamazakura）。
 */
@Mod.EventBusSubscriber(modid = Hanami.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HanamiClientSetup {

    private HanamiClientSetup() {}

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BlockEntityRenderers.register(HanamiBlockEntities.YAMAZAKURA_CHEST.get(),
                    ctx -> new VariantChestRenderer(ctx, false));
            BlockEntityRenderers.register(HanamiBlockEntities.YAMAZAKURA_TRAPPED_CHEST.get(),
                    ctx -> new VariantChestRenderer(ctx, true));

            Sheets.addWoodType(HanamiWoodTypes.YAMAZAKURA);

            setCutout(HanamiBlocks.YAMAZAKURA_DOOR.get());
            setCutout(HanamiBlocks.YAMAZAKURA_TRAPDOOR.get());
            setCutout(HanamiBlocks.YAMAZAKURA_LEAF_CARPET.get());
            setCutout(HanamiBlocks.YAMAZAKURA_LADDER.get());
            setCutout(HanamiBlocks.YAMAZAKURA_SAPLING.get());
            setCutout(HanamiBlocks.POTTED_YAMAZAKURA_SAPLING.get());
            setCutout(HanamiBlocks.AZALEA_BUSH.get());
            setCutout(HanamiBlocks.POTTED_AZALEA_BUSH.get());
        });
    }

    private static void setCutout(net.minecraft.world.level.block.Block block) {
        ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutoutMipped());
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HanamiModelLayers.YAMAZAKURA_BLOSSOM, YamazakuraBlossomModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HanamiEntities.YAMAZAKURA_BOAT.get(),
                ctx -> new FlowerBoatRenderer<>(ctx, Hanami.location("textures/entity/boat/yamazakura.png")));
        event.registerEntityRenderer(HanamiEntities.YAMAZAKURA_BLOSSOM.get(), YamazakuraBlossomRender::new);
        event.registerEntityRenderer(HanamiEntities.BLOMB.get(), BlombRenderer::new);
        event.registerEntityRenderer(HanamiEntities.THROWN_YAMAZAKURA_BLOSSOM.get(), ThrownYamazakuraBlossomRender::new);
        // 覆盖原版掉落物渲染器：仅山樱花掉落物满亮，其它物品透传原版逻辑
        event.registerEntityRenderer(net.minecraft.world.entity.EntityType.ITEM, YamazakuraItemEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HanamiParticles.BLOSSOM.get(), BlossomParticle.Factory::new);
        event.registerSpriteSet(HanamiParticles.BLOSSOM_PETAL.get(), BlossomPetalParticle.Factory::new);
    }
}
