package com.teamaurora.hanami.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.teamaurora.hanami.common.entity.YamazakuraBlossomEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;

import java.util.EnumSet;

/**
 * 花瓣实体模型：16×16 贴图，一个水平单面平面。
 *
 * <p><b>0 厚双面会 z-fighting，开 cull 又会被优化模组的剔除搞没</b>：1.16 的
 * {@code addBox(-8,8,-8,16,0,16)} 是 0 厚平面，会生成上下两个完全共面的 quad。
 * 若两面都画（NoCull）→ 深度冲突、上下闪；若开 cull 只画一面 → 依赖背面剔除、
 * 朝下面被剔除（下方看不见），且 Sodium/Embeddium 等优化模组会改剔除逻辑、不可靠。
 *
 * <p><b>最佳等价方案</b>：只生成 <b>一个 DOWN 面</b>（{@link EnumSet}{@code .of(DOWN)}），配合
 * {@code entityCutoutNoCull}（NO_CULL）。单面→无共面→不闪；NoCull→正反两面都绘制→上下都可见、
 * 不依赖剔除。选 DOWN 而非 UP 是为了"全亮"：{@code LivingEntityRenderer} 渲染前 {@code scale(-1,-1,1)}
 * 把 DOWN 法线翻成朝上，方向光 y 分量为正 → {@code mix_light} 饱和到 1.0（详见 {@link #createBodyLayer}）。
 */
public class YamazakuraBlossomModel<T extends YamazakuraBlossomEntity> extends EntityModel<T> {

    private final ModelPart square;

    public YamazakuraBlossomModel(ModelPart root) {
        this.square = root.getChild("square");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 用 DOWN 面而非 UP 面：LivingEntityRenderer 渲染前强制 scale(-1,-1,1)，法线经其逆转置后
        // 整体翻转。UP 面法线(0,1,0)翻成(0,-1,0)朝下 → entity shader 的 minecraft_mix_light 算成
        // lightAccum=0.4（暗）；DOWN 面法线(0,-1,0)翻成(0,1,0)朝上 → light0/light1 均为正 →
        // lightAccum=min(1, 1.62*0.6+0.4)=1.0，花瓣全亮。这正是 1.16 glowType 关 diffuse 后"全亮"
        // 的零 shader 等价实现（方向光方向 DIFFUSE_LIGHT_0/1 的 y 分量为正）。
        root.addOrReplaceChild("square",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, 8.0F, -8.0F, 16, 0, 16,
                        EnumSet.of(Direction.DOWN)),
                PartPose.offset(0.0F, 16.0F, 0.0F));
        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.square.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, 1.0F);
    }
}
