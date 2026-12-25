package com.teamaurora.bayou_blues.common.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.content.building.block.VariantTrappedChestBlock;
import org.violetmoon.quark.content.building.module.VariantChestsModule.IVariantChest;

/**
 * 变体箱该贴哪张皮。
 *
 * <p>Quark 的 VariantChestRenderer 把"是不是陷阱箱"写死在渲染器的构造参数上，于是
 * 一个 BE 类型只能对应一种皮肤。蓝花楹与紫荆的普通箱、陷阱箱共用一个 BE 类，但各自
 * 注册为独立的 BE 类型（普通/陷阱各一），照 Quark 的写法陷阱箱会贴成普通箱。这里改为
 * 按方块判定皮肤，与 BE 类型怎么拆无关。
 *
 * <p>刻意不引用任何客户端类，使常驻 GameTest 能直接断言命名。
 */
public final class ChestSkins {

    private ChestSkins() {}

    public static boolean isTrapped(Block block, boolean rendererFlag) {
        return rendererFlag || block instanceof VariantTrappedChestBlock;
    }

    public static String skin(boolean trapped, ChestType type) {
        return switch (type) {
            case SINGLE -> trapped ? "trap" : "normal";
            case LEFT -> trapped ? "trap_left" : "left";
            case RIGHT -> trapped ? "trap_right" : "right";
        };
    }

    /** 相对图集根目录的贴图路径，方块不是变体箱时返回 null。 */
    @Nullable
    public static String texturePath(Block block, boolean trapped, ChestType type) {
        if (!(block instanceof IVariantChest variant)) {
            return null;
        }
        return variant.getTextureFolder() + "/" + variant.getTexturePath() + "/" + skin(trapped, type);
    }
}
