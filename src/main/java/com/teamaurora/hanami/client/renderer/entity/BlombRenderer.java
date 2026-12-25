package com.teamaurora.hanami.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamaurora.hanami.common.entity.BlombEntity;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 花瓣炸弹渲染器（1.16 照抄 Team Abnormals 的 Savage &amp; Ravage 实现）。
 * 剩余引信 &lt;10t 时按平方膨胀；闪白时 overlay UV(1.0)/v10；光级覆写取最亮（§3.15）。
 */
public class BlombRenderer extends EntityRenderer<BlombEntity> {

    public BlombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(BlombEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.5D, 0.0D);
        if ((float) entity.getFuse() - partialTicks + 1.0F < 10.0F) {
            float f = 1.0F - ((float) entity.getFuse() - partialTicks + 1.0F) / 10.0F;
            f = Mth.clamp(f, 0.0F, 1.0F);
            f *= f;
            f *= f;
            float f1 = 1.0F + f * 0.3F;
            poseStack.scale(f1, f1, f1);
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.translate(-0.5D, -0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderBombFlash(HanamiBlocks.BLOMB.get().defaultBlockState(), poseStack, buffer, packedLight,
                entity.getFuse() / 5 % 2 == 0);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    public static void renderBombFlash(BlockState blockState, PoseStack poseStack, MultiBufferSource buffer,
                                       int packedLight, boolean doFullBright) {
        int overlay = doFullBright
                ? OverlayTexture.pack(OverlayTexture.u(1.0F), 10)
                : OverlayTexture.NO_OVERLAY;
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(blockState, poseStack, buffer, packedLight, overlay);
    }

    @Override
    public ResourceLocation getTextureLocation(BlombEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    protected int getBlockLightLevel(BlombEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(BlombEntity entity, BlockPos pos) {
        return 0;
    }
}
