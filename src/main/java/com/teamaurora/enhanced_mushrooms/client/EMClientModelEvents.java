package com.teamaurora.enhanced_mushrooms.client;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = EnhancedMushrooms.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class EMClientModelEvents {
    private static final ResourceLocation QUARK_STEM = ResourceLocation.fromNamespaceAndPath("quark", "glow_shroom_stem");
    private static final ResourceLocation MODEL_Y = ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, "block/glow_shroom_stem");
    private static final ResourceLocation MODEL_X = ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, "block/glow_shroom_stem_x");
    private static final ResourceLocation MODEL_Z = ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, "block/glow_shroom_stem_z");

    private EMClientModelEvents() {
    }

    @SubscribeEvent
    public static void onRegisterAdditional(ModelEvent.RegisterAdditional event) {
        event.register(MODEL_Y);
        event.register(MODEL_X);
        event.register(MODEL_Z);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Block stemBlock = BuiltInRegistries.BLOCK.get(QUARK_STEM);
        if (stemBlock == null || stemBlock == Blocks.AIR) {
            EnhancedMushrooms.LOGGER.error("Could not find quark:glow_shroom_stem while applying client models");
            return;
        }

        BakedModel modelY = event.getModels().get(MODEL_Y);
        BakedModel modelX = event.getModels().get(MODEL_X);
        BakedModel modelZ = event.getModels().get(MODEL_Z);
        if (modelY == null || modelX == null || modelZ == null) {
            EnhancedMushrooms.LOGGER.error("Missing glow_shroom stem axis models: y={}, x={}, z={}", modelY != null, modelX != null, modelZ != null);
            return;
        }

        List<BlockState> possibleStates = stemBlock.getStateDefinition().getPossibleStates();
        Object2IntMap<BlockState> modelGroups = event.getModelBakery().getModelGroups();
        int nextGroup = 1;
        for (BlockState state : modelGroups.keySet()) {
            int group = modelGroups.getInt(state);
            if (group >= nextGroup) {
                nextGroup = group + 1;
            }
        }
        int groupY = nextGroup++;
        int groupX = nextGroup++;
        int groupZ = nextGroup++;

        for (BlockState state : possibleStates) {
            if (!state.hasProperty(RotatedPillarBlock.AXIS)) {
                continue;
            }
            Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
            BakedModel model;
            int group;
            switch (axis) {
                case X -> {
                    model = modelX;
                    group = groupX;
                }
                case Z -> {
                    model = modelZ;
                    group = groupZ;
                }
                default -> {
                    model = modelY;
                    group = groupY;
                }
            }
            event.getModels().put(BlockModelShaper.stateToModelLocation(state), model);
            modelGroups.put(state, group);
        }

        event.getModels().put(new ModelResourceLocation(QUARK_STEM, "inventory"), modelY);
    }
}
