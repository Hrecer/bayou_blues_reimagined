package com.teamaurora.bayou_blues.core.other.tags;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 本模组的方块标签引用。数据文件在 {@code data/bayou_blues/tags/blocks/}。
 */
public final class FlowerBlockTags {
    public static final TagKey<Block> JACARANDA_LOGS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BayouBlues.MOD_ID, "jacaranda_logs"));
    public static final TagKey<Block> REDBUD_LOGS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BayouBlues.MOD_ID, "redbud_logs"));

    // 断树补全判定用的超集：三套木材的原木与木（含去皮、开花变种）。
    // 与上面两个 tag 分开，是因为前者另有配方/合成组用途，不适合当通用白名单。
    public static final TagKey<Block> TREE_LOGS =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BayouBlues.MOD_ID, "tree_logs"));

    private FlowerBlockTags() {
    }
}
