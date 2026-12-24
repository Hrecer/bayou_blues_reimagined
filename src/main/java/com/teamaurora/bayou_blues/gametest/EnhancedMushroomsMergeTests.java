package com.teamaurora.bayou_blues.gametest;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Enhanced Mushrooms 并入的常驻回归网，两条断言各自可红：
 * 1) EM 的每个注册名都必须真的落在宿主注册表里（含唯一被点名的原版接管 minecraft:mushroom_stem）；
 * 2) bayou_blues 命名空间下的每个牌子必须在正确的 BE validBlocks 集合里，且不得同时出现在对面。
 *
 * <p>名单写死而不是在运行期扫描其它工程，避免依赖本地目录结构。
 */
@GameTestHolder("bayou_blues")
@PrefixGameTestTemplate(false)
public class EnhancedMushroomsMergeTests {
    private static final String[] EM_NAMES = {
            "chiseled_bookshelf", "stripped_mushroom_stem", "stripped_mushroom_hyphae", "mushroom_stem", "mushroom_hyphae",
            "mushroom_planks", "mushroom_stairs", "mushroom_slab", "mushroom_pressure_plate", "mushroom_button",
            "mushroom_fence", "mushroom_fence_gate", "mushroom_door", "mushroom_trapdoor", "mushroom_boards",
            "mushroom_bookshelf", "chiseled_mushroom_bookshelf", "mushroom_ladder", "mushroom_chest", "mushroom_trapped_chest",
            "mushroom_cabinet", "vertical_mushroom_planks", "mushroom_vertical_slab", "mushroom_post", "stripped_mushroom_post",
            "stripped_brown_mushroom_stem", "stripped_brown_mushroom_hyphae", "brown_mushroom_stem", "brown_mushroom_hyphae", "brown_mushroom_planks",
            "brown_mushroom_stairs", "brown_mushroom_slab", "brown_mushroom_pressure_plate", "brown_mushroom_button", "brown_mushroom_fence",
            "brown_mushroom_fence_gate", "brown_mushroom_door", "brown_mushroom_trapdoor", "brown_mushroom_bookshelf", "brown_mushroom_ladder",
            "brown_mushroom_chest", "brown_mushroom_trapped_chest", "brown_mushroom_cabinet", "vertical_brown_mushroom_planks", "brown_mushroom_vertical_slab",
            "brown_mushroom_post", "stripped_brown_mushroom_post", "stripped_glow_shroom_stem", "stripped_glow_shroom_hyphae", "glow_shroom_hyphae",
            "glow_shroom_planks", "glow_shroom_stairs", "glow_shroom_slab", "glow_shroom_pressure_plate", "glow_shroom_button",
            "glow_shroom_fence", "glow_shroom_fence_gate", "glow_shroom_door", "glow_shroom_trapdoor", "vertical_glow_shroom_planks",
            "glow_shroom_vertical_slab", "glow_shroom_bookshelf", "glow_shroom_ladder", "glow_shroom_chest", "glow_shroom_trapped_chest",
            "glow_shroom_post", "stripped_glow_shroom_post", "mushroom_beehive", "brown_mushroom_beehive", "glow_shroom_beehive",
            "mushroom_furnace_boat", "large_mushroom_boat", "brown_mushroom_boat", "glow_shroom_boat", "roasted_mushrooms",
            "beef_stew", "enhanced_mushrooms", "mushroom_sign", "mushroom_wall_sign", "mushroom_hanging_sign",
            "mushroom_wall_hanging_sign", "brown_mushroom_sign", "brown_mushroom_wall_sign", "glow_shroom_sign", "glow_shroom_wall_sign"
    };

    private static final List<Map.Entry<String, Registry<?>>> REGS = List.of(
            Map.entry("block", BuiltInRegistries.BLOCK),
            Map.entry("item", BuiltInRegistries.ITEM),
            Map.entry("block_entity_type", BuiltInRegistries.BLOCK_ENTITY_TYPE),
            Map.entry("entity_type", BuiltInRegistries.ENTITY_TYPE),
            Map.entry("point_of_interest_type", BuiltInRegistries.POINT_OF_INTEREST_TYPE),
            Map.entry("creative_mode_tab", BuiltInRegistries.CREATIVE_MODE_TAB));

    /** 被点名的原版接管项：只有它可以（且必须）在 minecraft 命名空间下由我们的类顶替。 */
    private static final String VANILLA_TAKEOVER = "mushroom_stem";

    @GameTest(template = "empty", timeoutTicks = 600)
    public void emNamesAreRegistered(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (String n : EM_NAMES) {
            boolean ours = hits("bayou_blues", n) > 0;
            if (!ours && VANILLA_TAKEOVER.equals(n)) {
                ours = hitsOwnedByUs("minecraft", n);
            }
            if (!ours) {
                missing.add(n);
            }
        }
        if (!missing.isEmpty()) {
            helper.fail("EM 注册名缺失 " + missing.size() + " 个: " + missing);
        }
        if (hits("bayou_blues", "beehive") == 0) {
            helper.fail("宿主自有 POI bayou_blues:beehive 不在册（P3 要求宿主不动）");
        }
        if (hits("bayou_blues", "mushroom_beehive") == 0) {
            helper.fail("P3 改名未生效：bayou_blues:mushroom_beehive 不在册");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void signBlocksRouteToCorrectBlockEntityType(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        int standing = 0;
        int hanging = 0;
        for (Block bl : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(bl);
            if (id == null || !"bayou_blues".equals(id.getNamespace())) {
                continue;
            }
            boolean isStanding = bl instanceof StandingSignBlock || bl instanceof WallSignBlock;
            boolean isHanging = bl instanceof CeilingHangingSignBlock || bl instanceof WallHangingSignBlock;
            if (!isStanding && !isHanging) {
                continue;
            }
            if (isStanding) {
                standing++;
            } else {
                hanging++;
            }
            boolean in = (isStanding ? BlockEntityType.SIGN : BlockEntityType.HANGING_SIGN).validBlocks.contains(bl);
            boolean wrongSide = (isStanding ? BlockEntityType.HANGING_SIGN : BlockEntityType.SIGN).validBlocks.contains(bl);
            if (!in || wrongSide) {
                bad.add(id + " standing=" + isStanding + " 在册=" + in + " 误入对面=" + wrongSide);
            }
        }
        if (hanging < 2) {
            helper.fail("挂牌未被注册（预期至少 2 个，实测 " + hanging + "），本测试失去意义");
        }
        if (!bad.isEmpty()) {
            helper.fail("牌子 validBlocks 归位异常 " + bad.size() + " 个: " + bad);
        }
        helper.succeed();
    }

    private static int hits(String ns, String path) {
        int c = 0;
        for (Map.Entry<String, Registry<?>> r : REGS) {
            if (r.getValue().getOptional(new ResourceLocation(ns, path)).isPresent()) {
                c++;
            }
        }
        return c;
    }

    private static boolean hitsOwnedByUs(String ns, String path) {
        for (Map.Entry<String, Registry<?>> r : REGS) {
            Object v = r.getValue().getOptional(new ResourceLocation(ns, path)).orElse(null);
            if (v != null && v.getClass().getName().startsWith("com.teamaurora.enhanced_mushrooms")) {
                return true;
            }
        }
        return false;
    }
}
