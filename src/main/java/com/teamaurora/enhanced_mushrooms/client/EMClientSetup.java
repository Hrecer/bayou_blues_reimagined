package com.teamaurora.enhanced_mushrooms.client;

import com.teamaurora.enhanced_mushrooms.client.renderer.boat.EMBoatRenderer;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlockEntities;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import com.teamaurora.enhanced_mushrooms.core.registry.EMEntities;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.violetmoon.quark.content.building.client.render.be.VariantChestRenderer;

@Mod.EventBusSubscriber(modid = EnhancedMushrooms.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EMClientSetup {
    private EMClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            Sheets.addWoodType(EMBlocks.EMProperties.MUSHROOM_WOOD_TYPE);
            Sheets.addWoodType(EMBlocks.EMProperties.BROWN_WOOD_TYPE);
            Sheets.addWoodType(EMBlocks.EMProperties.GLOWSHROOM_WOOD_TYPE);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(EMBlockEntities.MUSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, false));
        event.registerBlockEntityRenderer(EMBlockEntities.TRAPPED_MUSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, true));
        event.registerBlockEntityRenderer(EMBlockEntities.BROWN_MUSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, false));
        event.registerBlockEntityRenderer(EMBlockEntities.TRAPPED_BROWN_MUSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, true));
        event.registerBlockEntityRenderer(EMBlockEntities.GLOWSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, false));
        event.registerBlockEntityRenderer(EMBlockEntities.TRAPPED_GLOWSHROOM_CHEST.get(), ctx -> new VariantChestRenderer(ctx, true));

        boatRenderer(event, EMEntities.MUSHROOM_BOAT.get(), false, "mushroom");
        boatRenderer(event, EMEntities.MUSHROOM_CHEST_BOAT.get(), true, "mushroom");
        boatRenderer(event, EMEntities.BROWN_MUSHROOM_BOAT.get(), false, "brown_mushroom");
        boatRenderer(event, EMEntities.GLOWSHROOM_BOAT.get(), false, "glow_shroom");
    }

    private static <T extends Boat> void boatRenderer(EntityRenderersEvent.RegisterRenderers event,
                                                       EntityType<T> type, boolean chest, String wood) {
        ResourceLocation texture = new ResourceLocation(EnhancedMushrooms.MOD_ID,
                chest ? "textures/entity/chest_boat/" + wood + ".png" : "textures/entity/boat/" + wood + ".png");
        event.registerEntityRenderer(type, ctx -> new EMBoatRenderer<>(ctx,
                chest ? new ChestBoatModel(ctx.bakeLayer(EMBoatRenderer.boatLayer(true)))
                      : new BoatModel(ctx.bakeLayer(EMBoatRenderer.boatLayer(false))), texture));
    }
}
