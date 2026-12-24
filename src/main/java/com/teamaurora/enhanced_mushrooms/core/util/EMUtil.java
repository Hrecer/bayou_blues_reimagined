package com.teamaurora.enhanced_mushrooms.core.util;

import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;

public final class EMUtil {
    private static final Method SET_FLAMMABLE = ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class);

    static {
        SET_FLAMMABLE.setAccessible(true);
    }

    private EMUtil() {}

    // P1 定案后不再有 datagen 分支：生成物已冻结为手写资源，此处只按运行期实际安装情况判定。
    public static boolean compatLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static void registerFlammable(Block block, int encouragement, int flammability) {
        try {
            SET_FLAMMABLE.invoke(Blocks.FIRE, block, encouragement, flammability);
        } catch (Exception e) {
            EnhancedMushrooms.LOGGER.error("Failed to register flammable block: " + block, e);
        }
    }

    public static void registerCompostable(ItemLike item, float chance) {
        ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
    }
}
