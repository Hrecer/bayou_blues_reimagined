package com.teamaurora.hanami.core;

import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hanami 并入宿主后的常量/工具类（原 {@code @Mod} 主类已拆除，注册逻辑拆入
 * {@link com.teamaurora.bayou_blues.core.BayouBlues}）。
 *
 * <p>H1 阶段 {@code MODID} 暂为 {@code "hanami"}；H2 改为 {@code "bayou_blues"} 后，
 * 所有 {@code Hanami.MODID}/{@code Hanami.location(...)} 引用自动指向新命名空间。
 */
public class Hanami {
    public static final String MODID = "hanami";
    public static final Logger LOGGER = LogManager.getLogger();

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
