package com.teamaurora.hanami.client.renderer.entity;

import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * 掉落物渲染器：仅让山樱花掉落物自身满亮（不照亮环境），其余物品完全走原版逻辑。
 * <p>
 * 原版 {@code EntityRenderer#getPackedLightCoords} 是 final，内部调用可重写的
 * {@code getBlockLightLevel}/{@code getSkyLightLevel}。这里只改这两个光照采样，不碰
 * {@code render} 流程，等价于"这个物品永远处在满光环境"：掉落物 shader
 * （{@code rendertype_item_entity_translucent_cull}）会把 lightmap 采样乘进颜色，
 * 满光后即不再被环境明暗压暗。其它物品透传给原版实现，行为零变化。
 */
public class YamazakuraItemEntityRenderer extends ItemEntityRenderer {

    public YamazakuraItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static boolean isYamazakuraFlower(ItemEntity entity) {
        return entity.getItem().is(HanamiItems.YAMAZAKURA_FLOWER.get());
    }

    @Override
    protected int getBlockLightLevel(ItemEntity entity, BlockPos pos) {
        return isYamazakuraFlower(entity) ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    protected int getSkyLightLevel(ItemEntity entity, BlockPos pos) {
        return isYamazakuraFlower(entity) ? 15 : super.getSkyLightLevel(entity, pos);
    }
}
