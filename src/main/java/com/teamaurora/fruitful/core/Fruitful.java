package com.teamaurora.fruitful.core;

import com.mojang.logging.LogUtils;
import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * 常量/工具持有者（原 Fruitful 的 {@code @Mod} 主类，已并入 Bayou Blues）。
 * <p>
 * {@code @Mod} 注解与构造函数已移除：一个 modid 只能有一个模块入口，注册器接线搬到
 * {@code BayouBlues} 构造函数。保留本类使各注册器的 {@code Fruitful.MODID} /
 * {@code Fruitful.resLoc(...)} 引用零改动。{@link #MODID} 即宿主 modid。
 */
public final class Fruitful {
    public static final String MODID = BayouBlues.MOD_ID;
    public static final Logger LOGGER = LogUtils.getLogger();

    private Fruitful() {
    }

    public static ResourceLocation resLoc(String path) {
        return new ResourceLocation(MODID, path);
    }
}
