package com.teamaurora.bayou_blues.client;

import com.teamaurora.bayou_blues.common.util.ChestSkins;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.building.client.render.be.VariantChestRenderer;
import org.violetmoon.quark.content.building.module.VariantChestsModule.IVariantChest;

import java.util.HashMap;
import java.util.Map;

/**
 * 陷阱箱皮肤按方块判定的变体箱渲染器。
 *
 * <p>Quark 的 {@link VariantChestRenderer} 用构造参数 {@code isTrap} 决定贴图名，
 * 而蓝花楹/紫荆的普通箱与陷阱箱共用一个 BE 类型，只能注册一个渲染器，于是陷阱箱贴成普通箱皮、
 * {@code trap*.png} 永远用不到。丝柏/山樱/EM 三套是靠"把 BE 类型拆开"绕开这个问题的；
 * 拆 BE 类型治不了根，本类直接按方块判，BE 类型怎么注册都对。
 *
 * <p>命名逻辑在 {@link ChestSkins}，那份是无客户端依赖的纯函数，可被常驻 GameTest 断言。
 */
public class ChestSkinRenderer extends VariantChestRenderer {

    private final Map<Pair<Block, ChestType>, Material> resolved = new HashMap<>();

    public ChestSkinRenderer(BlockEntityRendererProvider.Context context, boolean isTrap) {
        super(context, isTrap);
    }

    @Nullable
    @Override
    public Material getMaterial(ChestBlockEntity tile, ChestType type) {
        Block block = tile.getBlockState().getBlock();
        if (!(block instanceof IVariantChest)) {
            return null;
        }
        return resolved.computeIfAbsent(Pair.of(block, type),
                key -> new Material(Sheets.CHEST_SHEET, new ResourceLocation(Quark.MOD_ID,
                        ChestSkins.texturePath(block, ChestSkins.isTrapped(block, isTrap), type))));
    }
}
