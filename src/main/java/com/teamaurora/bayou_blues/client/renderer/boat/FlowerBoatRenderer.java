package com.teamaurora.bayou_blues.client.renderer.boat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Quaternionf;

import javax.annotation.Nonnull;

/**
 * 木材船渲染器：原版船模型 + 指定贴图。泛型化后可供多种木材船复用。
 */
public class FlowerBoatRenderer<T extends Boat> extends EntityRenderer<T> {
    // 复用原版橡木船模型层（ModelLayerLocation + fromNamespaceAndPath）
    public static ModelLayerLocation boatLayer(boolean chest) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("minecraft", chest ? "chest_boat/oak" : "boat/oak"), "main");
    }

    private final BoatModel model;
    private final ResourceLocation texture;

    public FlowerBoatRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        this(context, new BoatModel(context.bakeLayer(boatLayer(false))), texture);
    }

    public FlowerBoatRenderer(EntityRendererProvider.Context context, BoatModel model, ResourceLocation texture) {
        super(context);
        this.shadowRadius = 0.8F;
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void render(T boat, float entityYaw, float partialTicks, PoseStack poseStack,
                       @Nonnull MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.375F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        float hurtTime = (float) boat.getHurtTime() - partialTicks;
        float damage = boat.getDamage() - partialTicks;
        if (damage < 0.0F) {
            damage = 0.0F;
        }
        if (hurtTime > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurtTime) * hurtTime * damage / 10.0F * (float) boat.getHurtDir()));
        }
        float bubbleAngle = boat.getBubbleAngle(partialTicks);
        if (!Mth.equal(bubbleAngle, 0.0F)) {
            poseStack.mulPose(new Quaternionf().setAngleAxis(boat.getBubbleAngle(partialTicks) * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        this.model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
        VertexConsumer vertexConsumer = buffer.getBuffer(this.model.renderType(this.getTextureLocation(boat)));
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        if (!boat.isUnderWater()) {
            VertexConsumer waterMask = buffer.getBuffer(RenderType.waterMask());
            this.model.waterPatch().render(poseStack, waterMask, packedLight, OverlayTexture.NO_OVERLAY);
        }
        poseStack.popPose();
        super.render(boat, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    @Nonnull
    public ResourceLocation getTextureLocation(@Nonnull T entity) {
        return this.texture;
    }
}
