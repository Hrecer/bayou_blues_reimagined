package com.teamaurora.hanami.client.renderer.entity;

import com.teamaurora.hanami.client.HanamiModelLayers;
import com.teamaurora.hanami.client.model.YamazakuraBlossomModel;
import com.teamaurora.hanami.common.entity.YamazakuraBlossomEntity;
import com.teamaurora.hanami.core.Hanami;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * 花瓣渲染器。1.16 用自定义 glowType（关方向光照 + 关 lightmap + 开 cull）实现"纯纹理原色全亮"。
 *
 * <p><b>1.20.1 现实（查真实 shader 确认）</b>：所有正常 entity shader 的顶点着色器都调用
 * {@code minecraft_mix_light(...Normal...)} 做方向光照（{@code light.glsl}：最暗 {@code lightAccum=0.4}），
 * 没有现成类型能"关方向光"。但 {@code LivingEntityRenderer} 渲染前 {@code scale(-1,-1,1)} 翻转法线，
 * 且方向光 {@code DIFFUSE_LIGHT_0/1} 的 y 分量为正——因此让模型只生成一个 <b>DOWN 面</b>，
 * 其法线经翻转后朝上，{@code mix_light} 饱和到 1.0，即可零 shader 复刻 1.16 的"全亮"。
 *
 * <p><b>最终方案</b>：模型单面 DOWN + {@code entityCutoutNoCull}（NO_CULL、cutout 不透明不混合→不透水）
 * + 光级覆写（block15/sky0=240）。全亮、不闪、不透水、上下可见、不依赖剔除。
 */
public class YamazakuraBlossomRender
        extends LivingEntityRenderer<YamazakuraBlossomEntity, YamazakuraBlossomModel<YamazakuraBlossomEntity>> {

    private static final ResourceLocation TEXTURE = Hanami.location("textures/entity/yamazakura_blossom.png");

    public YamazakuraBlossomRender(EntityRendererProvider.Context context) {
        super(context, new YamazakuraBlossomModel<>(context.bakeLayer(HanamiModelLayers.YAMAZAKURA_BLOSSOM)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(YamazakuraBlossomEntity entity) {
        return TEXTURE;
    }

    @Override
    protected boolean shouldShowName(YamazakuraBlossomEntity entity) {
        return false;
    }

    @Override
    protected int getBlockLightLevel(YamazakuraBlossomEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(YamazakuraBlossomEntity entity, BlockPos pos) {
        return 0;
    }

    /**
     * 现成 {@code entityCutoutNoCull}：NO_CULL（不依赖背面剔除、两面可见、对优化模组稳健）+ cutout
     * （不透明、不混合 → 不透水）。配合模型单面 DOWN → 无共面、不闪，且 DOWN 法线经
     * {@code scale(-1,-1,1)} 翻转后朝上使 {@code mix_light} 饱和到 1.0 → 全亮（见模型 createBodyLayer）。
     * 光级覆写（block15/sky0=240）让 lightmap 落在接近满亮处。
     */
    @Override
    protected RenderType getRenderType(YamazakuraBlossomEntity entity, boolean bodyVisible,
                                       boolean translucent, boolean glowing) {
        return RenderType.entityCutoutNoCull(TEXTURE);
    }
}
