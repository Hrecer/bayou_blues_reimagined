package com.teamaurora.hanami.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamaurora.hanami.common.entity.ThrownYamazakuraBlossomEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 投掷山樱花渲染器。1.16 用 Buffer 重定向到自定义 glowType；1.20.1 直接
 * {@code renderStatic(item, GROUND, 240, NO_OVERLAY, ...)} 给最亮采样（§3.15）。
 */
public class ThrownYamazakuraBlossomRender extends EntityRenderer<ThrownYamazakuraBlossomEntity> {

    private final ItemRenderer itemRenderer;

    public ThrownYamazakuraBlossomRender(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ThrownYamazakuraBlossomEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12.25)) {
            poseStack.pushPose();
            poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, 240,
                    OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
            poseStack.popPose();
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownYamazakuraBlossomEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
