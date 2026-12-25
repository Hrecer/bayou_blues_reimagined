package com.teamaurora.enhanced_mushrooms.core.other.conditions;

import com.google.gson.JsonObject;
import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public class EMFoodRecipeCondition implements ICondition {
    private final ResourceLocation id;

    public EMFoodRecipeCondition(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getID() {
        return this.id;
    }

    @Override
    public boolean test(IContext context) {
        return BayouBluesConfig.COMMON.foodObtainable.get();
    }

    public static class Serializer implements IConditionSerializer<EMFoodRecipeCondition> {
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, "foods_enabled");

        @Override
        public void write(JsonObject json, EMFoodRecipeCondition value) {}

        @Override
        public EMFoodRecipeCondition read(JsonObject json) {
            return new EMFoodRecipeCondition(ID);
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
