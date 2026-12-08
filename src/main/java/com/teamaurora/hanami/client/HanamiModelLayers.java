package com.teamaurora.hanami.client;

import com.teamaurora.hanami.core.Hanami;
import net.minecraft.client.model.geom.ModelLayerLocation;

/** 客户端模型层；1.16 的 {@code EntityModel} 直接 new，1.20.1 必须经 LayerDefinition 烘焙。 */
public final class HanamiModelLayers {

    public static final ModelLayerLocation YAMAZAKURA_BLOSSOM =
            new ModelLayerLocation(Hanami.location("yamazakura_blossom"), "main");

    private HanamiModelLayers() {}
}
