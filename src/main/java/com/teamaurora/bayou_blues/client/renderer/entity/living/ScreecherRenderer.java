package com.teamaurora.bayou_blues.client.renderer.entity.living;

import com.teamaurora.bayou_blues.common.entity.living.Screecher;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 尖啸者渲染器。资源路径由 {@link DefaultedEntityGeoModel} 按 {@code screecher} 拼出：
 * geo/entity/screecher.geo.json、animations/entity/screecher.animation.json、
 * textures/entity/screecher.png。
 *
 * <p>走路/尖叫的切换由实体 {@code registerControllers} 里的动画控制器完成（尖叫优先），
 * 渲染器本身不再判断 {@code isMoving}——这修正了 1.18 渲染器"走路优先于尖叫"的 bug（§3.7 修正 2）。
 */
public class ScreecherRenderer extends GeoEntityRenderer<Screecher> {

    public ScreecherRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(BayouBlues.location("screecher")));
    }
}
