package com.teamaurora.hanami.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamaurora.hanami.common.entity.ThrownYamazakuraBlossomEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * 投掷山樱花渲染器（公告板物品 + 强制全亮）。
 *
 * <h2>背景：1.16 的"全亮"是怎么来的</h2>
 * 1.16 用自定义 {@code glowType} 明确关掉方向光（{@code DiffuseLightingState(false)}）与
 * lightmap（{@code LightmapState(false)}），输出纯纹理原色，与视角无关恒全亮。
 *
 * <h2>1.20.1 为什么会坏（上游参考版遗留缺陷，非本次合并引入）</h2>
 * 1.20.1 没有现成的"关方向光"实体渲染类型，上游参考版退而只把 lightmap 传 {@code 240}
 * （block=15 满亮），但<b>漏了方向光项</b>。物品的非 BlockItem 路径走
 * {@code itemEntityTranslucentCull}，其顶点着色器
 * {@code rendertype_item_entity_translucent_cull.vsh} 里
 * {@code vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color) * lightmap}，
 * 方向光<b>必然参与</b>。{@code light.glsl} 里
 * {@code lightAccum = min(1, (light0+light1)*0.6 + 0.4)}，<b>最暗下限 0.4</b>。
 *
 * <p>而本实体是<b>随相机旋转的公告板</b>：可见面法线在视图空间恒为 (0,0,1)（正对相机）。
 * 方向光常量 y 恒 +0.81，每帧用相机旋转矩阵转到视图空间（{@code Lighting.setupLevel}）。
 * 于是：水平视线 → 点积 +0.7/0 → {@code lightAccum≈0.82}（正常）；抬头 45° → 点积 0/0
 * → 0.4；<b>朝天 90° → 点积 ≤0/≤0 → 0.4，正对相机那一面发黑</b>。这就是"朝天投掷那一面
 * 不亮、平地投掷正常"的根因。
 *
 * <h2>修复：换绑到原版 {@code entity_alpha}（零 AT / 零自定义着色器 / 零 mixin）</h2>
 * 只把 {@link ItemRenderer} 的 buffer 换绑到
 * {@code RenderType.dragonExplosionAlpha(LOCATION_BLOCKS)}（即 {@code entity_alpha} 渲染类型）。
 * {@code rendertype_entity_alpha.vsh} <b>不含 {@code minecraft_mix_light}、也不采样 lightmap</b>，
 * 输出纯纹理色 → 等价 1.16"关方向光 + 关 lightmap"，与视角无关恒全亮。
 *
 * <p><b>为什么它安全、兼容性最高（逐条已核实）：</b>
 * <ul>
 *   <li>顶点格式同为 {@code NEW_ENTITY}，{@code putBulkData} 写入兼容；</li>
 *   <li>物品贴图本就在方块图集 {@code LOCATION_BLOCKS}，UV 不变；</li>
 *   <li>该类型非 {@code fixedBuffers}，{@code BufferSource.endLastBatch()} 会自动 {@code endBatch}
 *       收尾（{@code MultiBufferSource.java}），不会漏画；</li>
 *   <li>花瓣贴图二值 alpha 且该类型采样 {@code mipmap=false}，{@code color.a < vertexColor.a(=1.0)}
 *       等价标准镂空，不会啃边；</li>
 *   <li>NO_CULL + 写深度，深度正确；仅无雾（6 格飞行可忽略）；</li>
 *   <li>只用原版公开渲染类型：Sodium 不接管实体渲染、Iris 对 {@code entity_alpha} 有内建处理。</li>
 * </ul>
 *
 * <p><b>已排除的替代方案（勿走）：</b>自定义 {@code RenderType}（{@code RenderType.create}
 * 包级私有、{@code CompositeState} 为 protected → 必须加 AT）；自定义着色器（光影下不可靠）；
 * {@code entityCutout}/{@code Sheets.cutoutBlockSheet()}（仍含 {@code mix_light}）；区块
 * {@code RenderType.cutout()}（shader 带 {@code ChunkOffset}，实体批次下会被陈旧值位移）；
 * 改成水平面（侧看是薄片、看不见）。备选 {@code RenderType.beaconBeam(LOCATION_BLOCKS, true)}
 * 可行（同 BLOCK 格式、带雾），但半透明且不写深度，留作需要雾时再切换。
 *
 * <p><b>影响面仅此文件</b>；其余 6 处全亮实现（花瓣实体 / 掉落物 / 炸弹 / 两种粒子 / 树枝粒子）
 * 因法线世界固定或着色器无方向光，均不受相机俯仰影响，无需改动。详见合并方案 §5.11 / D13 / §12.10。
 */
public class ThrownYamazakuraBlossomRender extends EntityRenderer<ThrownYamazakuraBlossomEntity> {

    /**
     * 原版 {@code entity_alpha} 渲染类型：无方向光、无 lightmap、NO_CULL、写深度；
     * 物品贴图同处 {@link TextureAtlas#LOCATION_BLOCKS}，故可直接复用同一张精灵。
     */
    private static final RenderType GLOW = RenderType.dragonExplosionAlpha(TextureAtlas.LOCATION_BLOCKS);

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
            // ItemRenderer 只为无附魔主几何请求一次 buffer（本物品不可附魔，无 glint 分支），
            // 故任何请求都换绑到 GLOW 即可；模型/变换/贴图逻辑全部沿用原版。
            MultiBufferSource glowBuffer = type -> buffer.getBuffer(GLOW);
            this.itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.GROUND, 240,
                    OverlayTexture.NO_OVERLAY, poseStack, glowBuffer, entity.level(), entity.getId());
            poseStack.popPose();
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownYamazakuraBlossomEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
