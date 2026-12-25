package com.teamaurora.bayou_blues.common.util;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;

/**
 * 1.20.1 没有公开的堆肥/可燃注册 API，这里用最小实现：
 * <ul>
 *   <li>堆肥：直接写 {@link ComposterBlock#COMPOSTABLES}；</li>
 *   <li>可燃：反射调用 {@code FireBlock#setFlammable}（私有方法 {@code m_53444_}）。</li>
 * </ul>
 */
public final class ModUtil {

    private static final Method SET_FLAMMABLE;

    static {
        SET_FLAMMABLE = ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class);
        SET_FLAMMABLE.setAccessible(true);
    }

    private ModUtil() {}

    /**
     * 注册方块为可燃
     */
    public static void registerFlammable(Block block, int encouragement, int flammability) {
        if (block == null) {
            BayouBlues.LOGGER.warn("Attempted to register null block as flammable");
            return;
        }
        try {
            SET_FLAMMABLE.invoke(Blocks.FIRE, block, encouragement, flammability);
        } catch (Exception e) {
            BayouBlues.LOGGER.error("Failed to register flammable block: " + block, e);
        }
    }

    /**
     * 注册物品为堆肥材料
     */
    public static void registerCompostable(ItemLike item, float chance) {
        if (item == null) {
            BayouBlues.LOGGER.warn("Attempted to register null item as compostable");
            return;
        }
        ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
    }

    /** 运行期判断某个 mod 是否已加载（取代原 EMUtil.compatLoaded）。 */
    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
