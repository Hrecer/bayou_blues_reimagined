package com.teamaurora.bayou_blues.gametest;

import com.teamaurora.bayou_blues.common.util.ChestSkins;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.ChestType;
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
            "mushroom_chest_boat", "mushroom_furnace_boat", "large_mushroom_boat", "brown_mushroom_boat", "glow_shroom_boat",
            "roasted_mushrooms",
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

    /**
     * 三条共享静态表的并入后对账（R3 的常驻网）。全部是 E6 运行期实测值，改坏必红：
     * 1) EM 的 GlimmeringWealdModuleMixin 只顶替 quark 菌柄，菌盖与原版红/棕菌块必须仍是 Quark/原版类；
     * 2) E4 并集的标签两侧条目都在（宿主 cypress 与 EM mushroom 同标签并存）——含 P3 的两个 POI；
     * 3) ComposterBlock.COMPOSTABLES 里 EM 与宿主的键互不覆盖，EM 的配方确实进到了 RecipeManager。
     */
    @GameTest(template = "empty", timeoutTicks = 600)
    public void quarkStemSubstitutionIsSurgical(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        Block stem = BuiltInRegistries.BLOCK.getOptional(RL("quark:glow_shroom_stem")).orElse(null);
        if (stem == null) {
            helper.fail("quark:glow_shroom_stem 不在册——Quark 是宿主强制依赖，这条不该失败");
        } else if (!stem.getClass().getName().startsWith("com.teamaurora.enhanced_mushrooms")) {
            bad.add("菌柄未被顶替，仍是 " + stem.getClass().getName());
        }
        for (String n : new String[]{"quark:glow_shroom_block", "minecraft:red_mushroom_block", "minecraft:brown_mushroom_block"}) {
            Block bl = BuiltInRegistries.BLOCK.getOptional(RL(n)).orElse(null);
            if (bl == null) {
                bad.add(n + " 不在册");
            } else if (bl.getClass().getName().startsWith("com.teamaurora.enhanced_mushrooms")) {
                bad.add("越界顶替：" + n + " = " + bl.getClass().getName());
            }
        }
        if (!bad.isEmpty()) {
            helper.fail("跨模组方块顶替越界 " + bad.size() + " 项: " + bad);
        }
        helper.succeed();
    }

    /** 条目 = {命名空间, 注册名, 标签 id}；宿主侧同类条目成对写在同一张表里，漏并任何一侧都会红。 */
    private static final String[][] TAG_PAIRS = {
            {"bayou_blues:mushroom_boat", "minecraft:boats"}, {"bayou_blues:cypress_boat", "minecraft:boats"},
            {"bayou_blues:mushroom_chest", "forge:chests/wooden"}, {"bayou_blues:cypress_chest", "forge:chests/wooden"},
            {"bayou_blues:mushroom_trapped_chest", "forge:chests/trapped"}, {"bayou_blues:cypress_trapped_chest", "forge:chests/trapped"},
            {"bayou_blues:mushroom_beehive", "minecraft:beehives"}, {"bayou_blues:cypress_beehive", "minecraft:beehives"},
            {"bayou_blues:mushroom_ladder", "quark:ladders"}, {"bayou_blues:cypress_ladder", "quark:ladders"},
            {"bayou_blues:mushroom_planks", "minecraft:planks"}, {"bayou_blues:cypress_planks", "minecraft:planks"}};

    @GameTest(template = "empty", timeoutTicks = 600)
    public void mergedTagsHoldBothSides(GameTestHelper helper) {
        List<String> miss = new ArrayList<>();
        for (String[] pr : TAG_PAIRS) {
            ResourceLocation id = RL(pr[0]);
            Item it = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            Block bl = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            TagKey<Item> itk = TagKey.create(Registries.ITEM, RL(pr[1]));
            TagKey<Block> btk = TagKey.create(Registries.BLOCK, RL(pr[1]));
            boolean in = it != null && it.builtInRegistryHolder().is(itk)
                    || bl != null && bl.builtInRegistryHolder().is(btk);
            if (!in) {
                miss.add(pr[0] + " 不在 #" + pr[1]);
            }
        }
        for (String[] pr : new String[][]{{"bayou_blues:mushroom_beehive", "minecraft:bee_home"},
                {"bayou_blues:beehive", "minecraft:bee_home"}}) {
            var poi = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOptional(RL(pr[0])).orElse(null);
            if (poi == null || !BuiltInRegistries.POINT_OF_INTEREST_TYPE.wrapAsHolder(poi)
                    .is(TagKey.create(Registries.POINT_OF_INTEREST_TYPE, RL(pr[1])))) {
                miss.add("POI " + pr[0] + " 不在 #" + pr[1] + "（P3 蜂巢链断）");
            }
        }
        if (!miss.isEmpty()) {
            helper.fail("并集标签运行期缺 " + miss.size() + " 条: " + miss);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void mergedMapsAndRecipesSurviveMerge(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        Item roasted = BuiltInRegistries.ITEM.getOptional(RL("bayou_blues:roasted_mushrooms")).orElse(null);
        Item cypressSapling = BuiltInRegistries.ITEM.getOptional(RL("bayou_blues:cypress_sapling")).orElse(null);
        if (roasted == null || Math.abs(ComposterBlock.COMPOSTABLES.getFloat(roasted) - 0.85F) > 1e-4F) {
            bad.add("EM 堆肥值丢失：roasted_mushrooms = "
                    + (roasted == null ? "物品不在册" : ComposterBlock.COMPOSTABLES.getFloat(roasted)));
        }
        if (cypressSapling == null || Math.abs(ComposterBlock.COMPOSTABLES.getFloat(cypressSapling) - 0.3F) > 1e-4F) {
            bad.add("宿主堆肥值被覆盖：cypress_sapling = "
                    + (cypressSapling == null ? "物品不在册" : ComposterBlock.COMPOSTABLES.getFloat(cypressSapling)));
        }
        if (Math.abs(ComposterBlock.COMPOSTABLES.getFloat(Items.OAK_SAPLING) - 0.3F) > 1e-4F) {
            bad.add("原版堆肥值被改坏：oak_sapling = " + ComposterBlock.COMPOSTABLES.getFloat(Items.OAK_SAPLING));
        }
        var recipes = helper.getLevel().getServer().getRecipeManager();
        for (String id : new String[]{"bayou_blues:mushroom_planks", "bayou_blues:mushroom_boat",
                "bayou_blues:mushroom_chest", "bayou_blues:chiseled_mushroom_bookshelf",
                "bayou_blues:brown_mushroom_cabinet", "bayou_blues:mushroom_post",
                "bayou_blues:crafting/food/roasted_mushrooms", "bayou_blues:cypress_planks"}) {
            if (recipes.byKey(RL(id)).isEmpty()) {
                bad.add("配方未加载 " + id);
            }
        }
        int ours = 0;
        for (ResourceLocation k : (Iterable<ResourceLocation>) recipes.getRecipeIds()::iterator) {
            if ("bayou_blues".equals(k.getNamespace())) {
                ours++;
            }
        }
        if (ours < 460) {
            bad.add("bayou_blues 配方 id 总数 " + ours + " < 460（并入前基线约 308，EM 带来 162）");
        }
        if (!bad.isEmpty()) {
            helper.fail("并集静态表/配方对账失败 " + bad.size() + " 项: " + bad);
        }
        helper.succeed();
    }

    /**
     * 每个 EM 方块都必须能解析出自己的物品，否则创造栏会出现空槽、配方产物会变成空气。
     * 本批往创造栏补了 bayou_blues:brown_mushroom_stem（它走 createBlockNoItem + EMItems 里手写的
     * BlockItem 这条二段路），正是靠这条断言兜住。
     */
    @GameTest(template = "empty", timeoutTicks = 600)
    public void mergedBlockItemsResolveNonEmpty(GameTestHelper helper) {
        List<String> air = new ArrayList<>();
        int checked = 0;
        for (String n : EM_NAMES) {
            Block bl = BuiltInRegistries.BLOCK.getOptional(RL("bayou_blues:" + n)).orElse(null);
            if (bl == null) {
                continue;
            }
            checked++;
            ItemStack st = new ItemStack(bl);
            if (st.isEmpty() || st.getItem() == Items.AIR) {
                air.add(n);
            }
        }
        if (checked < 60) {
            helper.fail("只有 " + checked + " 个并入名能在 BLOCK 表查到，本测试失去意义");
        }
        Block stem = BuiltInRegistries.BLOCK.getOptional(RL("bayou_blues:brown_mushroom_stem")).orElse(null);
        Item stemItem = BuiltInRegistries.ITEM.getOptional(RL("bayou_blues:brown_mushroom_stem")).orElse(null);
        if (stem == null || stemItem == null || stem.asItem() != stemItem) {
            air.add("brown_mushroom_stem 的 方块→物品 映射断裂（block=" + stem + " item=" + stemItem + "）");
        }
        if (!air.isEmpty()) {
            helper.fail("方块物品解析失败 " + air.size() + " 个: " + air);
        }
        helper.succeed();
    }

    private static ResourceLocation RL(String s) {
        return ResourceLocation.tryParse(s);
    }

    /** [ChestType 名, 普通箱皮肤, 陷阱箱皮肤]，写死而不引 ChestSkins.skin，避免自证。 */
    private static final String[][] CHEST_SKINS = {
            {"single", "normal", "trap"}, {"left", "left", "trap_left"}, {"right", "right", "trap_right"}};

    private static final String[] CHEST_BLOCKS = {
            "cypress_chest", "cypress_trapped_chest", "yamazakura_chest", "yamazakura_trapped_chest",
            "jacaranda_chest", "jacaranda_trapped_chest", "redbud_chest", "redbud_trapped_chest",
            "mushroom_chest", "mushroom_trapped_chest", "brown_mushroom_chest", "brown_mushroom_trapped_chest",
            "glow_shroom_chest", "glow_shroom_trapped_chest"};

    /**
     * 箱子的皮肤判定与标签归属。
     *
     * <p>皮肤：蓝花楹/紫荆的普通箱与陷阱箱共用一个 BE 类型，注册给渲染器的 isTrap 只能是 false，
     * 所以判定必须由方块承担。这里固定传 false 走最坏情况，陷阱箱仍要得到 trap* 系皮肤。
     * <p>标签：14 个箱子都要在 #forge:chests/wooden 两侧（Quark 把陷阱变体箱也列进 wooden），
     * 7 个陷阱箱另在 #forge:chests/trapped 两侧，14 个都在 #minecraft:guarded_by_piglins——
     * 显式写死，不再靠 #blueprint:* 间接受装没装 Blueprint 影响。
     */
    @GameTest(template = "empty", timeoutTicks = 600)
    public void chestSkinsAndChestTagsAreConsistent(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        for (String name : CHEST_BLOCKS) {
            ResourceLocation id = RL("bayou_blues:" + name);
            Block bl = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            Item it = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (bl == null || it == null) {
                bad.add(name + " 方块或物品缺席");
                continue;
            }
            boolean trap = name.endsWith("_trapped_chest");
            for (String[] row : CHEST_SKINS) {
                ChestType ct = "single".equals(row[0]) ? ChestType.SINGLE
                        : "left".equals(row[0]) ? ChestType.LEFT : ChestType.RIGHT;
                String path = ChestSkins.texturePath(bl, ChestSkins.isTrapped(bl, false), ct);
                String skin = path == null ? "null" : path.substring(path.lastIndexOf('/') + 1);
                String want = trap ? row[2] : row[1];
                if (!want.equals(skin)) {
                    bad.add(name + "/" + row[0] + " 皮肤=" + skin + " 应为 " + want);
                }
            }
            if (!inBlockTag(bl, "forge:chests/wooden") || !inItemTag(it, "forge:chests/wooden")) {
                bad.add(name + " 缺 #forge:chests/wooden（方块或物品）");
            }
            if (trap && (!inBlockTag(bl, "forge:chests/trapped") || !inItemTag(it, "forge:chests/trapped"))) {
                bad.add(name + " 缺 #forge:chests/trapped（方块或物品）");
            }
            if (!inBlockTag(bl, "minecraft:guarded_by_piglins")) {
                bad.add(name + " 不在 #minecraft:guarded_by_piglins");
            }
            if (inBlockTag(bl, "quark:boatable_chests") || inItemTag(it, "quark:boatable_chests")) {
                bad.add(name + " 仍被登记进已无消费方的 #quark:boatable_chests");
            }
        }
        if (!bad.isEmpty()) {
            helper.fail("箱子皮肤/标签对账不符 " + bad.size() + " 条: " + bad);
        }
        helper.succeed();
    }

    private static boolean inBlockTag(Block bl, String tag) {
        return bl.builtInRegistryHolder().is(TagKey.create(Registries.BLOCK, RL(tag)));
    }

    private static boolean inItemTag(Item it, String tag) {
        return it.builtInRegistryHolder().is(TagKey.create(Registries.ITEM, RL(tag)));
    }

    private static int hits(String ns, String path) {
        int c = 0;
        for (Map.Entry<String, Registry<?>> r : REGS) {
            if (r.getValue().getOptional(ResourceLocation.fromNamespaceAndPath(ns, path)).isPresent()) {
                c++;
            }
        }
        return c;
    }

    private static boolean hitsOwnedByUs(String ns, String path) {
        for (Map.Entry<String, Registry<?>> r : REGS) {
            Object v = r.getValue().getOptional(ResourceLocation.fromNamespaceAndPath(ns, path)).orElse(null);
            if (v != null && v.getClass().getName().startsWith("com.teamaurora.enhanced_mushrooms")) {
                return true;
            }
        }
        return false;
    }
}
