package com.teamaurora.hanami.core;

import com.teamaurora.bayou_blues.common.util.ModUtil;
import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.hanami.common.data.YamazakuraBlossomDispenseBehavior;
import com.teamaurora.hanami.common.entity.HanamiBoatEntity;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.DispenserBlock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hanami 并入宿主后的常量/工具类（原 {@code @Mod} 主类已拆除，注册逻辑拆入
 * {@link com.teamaurora.bayou_blues.core.BayouBlues}）。{@code MODID} 已改 {@code "bayou_blues"}，
 * 所有 {@code Hanami.MODID}/{@code Hanami.location(...)} 引用自动指向新命名空间。
 */
public class Hanami {
    public static final String MODID = BayouBlues.MOD_ID;
    public static final Logger LOGGER = LogManager.getLogger();

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    /** 可燃 15（复用宿主 ModUtil）。 */
    public static void registerFlammables() {
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_LEAVES.get(), 30, 60);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_LOG.get(), 5, 5);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_WOOD.get(), 5, 5);
        ModUtil.registerFlammable(HanamiBlocks.STRIPPED_YAMAZAKURA_LOG.get(), 5, 5);
        ModUtil.registerFlammable(HanamiBlocks.STRIPPED_YAMAZAKURA_WOOD.get(), 5, 5);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_PLANKS.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_SLAB.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_STAIRS.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_FENCE.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_FENCE_GATE.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.VERTICAL_YAMAZAKURA_PLANKS.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_LEAF_CARPET.get(), 30, 60);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_VERTICAL_SLAB.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.YAMAZAKURA_BOOKSHELF.get(), 5, 20);
        ModUtil.registerFlammable(HanamiBlocks.BLOMB.get(), 15, 100);
    }

    /** 堆肥 8（复用宿主 ModUtil）。 */
    public static void registerCompostables() {
        ModUtil.registerCompostable(HanamiBlocks.YAMAZAKURA_LEAVES.get(), 0.3F);
        ModUtil.registerCompostable(HanamiBlocks.YAMAZAKURA_SAPLING.get(), 0.3F);
        ModUtil.registerCompostable(HanamiBlocks.YAMAZAKURA_LEAF_CARPET.get(), 0.3F);
        ModUtil.registerCompostable(HanamiItems.YAMAZAKURA_CHERRIES.get(), 0.65F);
        ModUtil.registerCompostable(HanamiItems.YAMAZAKURA_CHERRY_PIE.get(), 1.0F);
        ModUtil.registerCompostable(HanamiBlocks.BLACK_FOREST_GATEAU.get(), 1.0F);
        ModUtil.registerCompostable(HanamiItems.YAMAZAKURA_FLOWER.get(), 0.65F);
        ModUtil.registerCompostable(HanamiBlocks.AZALEA_BUSH.get(), 0.65F);
    }

    /** 发射器：山樱花、山樱船（船走泛型化后的宿主 FlowerBoatDispenseBehavior）。 */
    public static void registerDispensers() {
        DispenserBlock.registerBehavior(HanamiItems.YAMAZAKURA_FLOWER.get(), new YamazakuraBlossomDispenseBehavior());
        DispenserBlock.registerBehavior(HanamiItems.YAMAZAKURA_BOAT.get(),
                new com.teamaurora.bayou_blues.core.other.FlowerBoatDispenseBehavior<>(
                        () -> HanamiEntities.YAMAZAKURA_BOAT.get(), HanamiBoatEntity::new));
    }
}
