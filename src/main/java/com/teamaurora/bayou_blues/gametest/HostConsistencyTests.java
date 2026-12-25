package com.teamaurora.bayou_blues.gametest;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.bayou_blues.common.entity.CypressBoatEntity;
import com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity;
import com.teamaurora.bayou_blues.core.registry.BayouBluesBlocks;
import com.teamaurora.bayou_blues.core.registry.BayouBluesEntities;
import com.teamaurora.bayou_blues.core.registry.BayouBluesItems;
import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerEntities;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import com.teamaurora.hanami.common.entity.HanamiBoatEntity;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import com.teamaurora.hanami.core.registry.HanamiEntities;
import com.teamaurora.hanami.core.registry.HanamiItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder("bayou_blues")
@PrefixGameTestTemplate(false)
public class HostConsistencyTests {
    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath("bayou_blues", path);
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void beehiveRegistrationGatedConsistently(GameTestHelper helper) {
        boolean bb = ModList.get().isLoaded(CompatMods.BUZZIER_BEES);
        String[] beehives = {"cypress_beehive", "jacaranda_beehive", "redbud_beehive", "yamazakura_beehive",
                "mushroom_beehive", "brown_mushroom_beehive", "glow_shroom_beehive"};
        List<String> bad = new ArrayList<>();
        for (String name : beehives) {
            if (BuiltInRegistries.BLOCK.containsKey(rl(name)) != bb) bad.add("block " + name);
            if (BuiltInRegistries.ITEM.containsKey(rl(name)) != bb) bad.add("item " + name);
        }
        if (!bad.isEmpty()) helper.fail("蜂箱门控不一致（期望 buzzier_bees=" + bb + "）: " + bad);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void trappedChestBlockEntitiesSplitConsistently(GameTestHelper helper) {
        String[][] pairs = {
                {"cypress_chest", "cypress_trapped_chest"},
                {"jacaranda_chest", "jacaranda_trapped_chest"},
                {"redbud_chest", "redbud_trapped_chest"},
                {"yamazakura_chest", "yamazakura_trapped_chest"}
        };
        List<String> bad = new ArrayList<>();
        for (String[] pair : pairs) {
            BlockEntityType<?> normal = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(rl(pair[0]));
            BlockEntityType<?> trapped = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(rl(pair[1]));
            Block normalBlock = BuiltInRegistries.BLOCK.get(rl(pair[0]));
            Block trappedBlock = BuiltInRegistries.BLOCK.get(rl(pair[1]));
            if (normal == null || trapped == null) {
                bad.add("missing BE " + pair[0] + " / " + pair[1]);
                continue;
            }
            if (!normal.isValid(normalBlock.defaultBlockState()) || normal.isValid(trappedBlock.defaultBlockState()))
                bad.add(pair[0] + " validBlocks");
            if (!trapped.isValid(trappedBlock.defaultBlockState()) || trapped.isValid(normalBlock.defaultBlockState()))
                bad.add(pair[1] + " validBlocks");
        }
        if (!bad.isEmpty()) helper.fail("陷阱箱 BE 拆分不一致: " + bad);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void boatFallDropsUseOwnPlanks(GameTestHelper helper) {
        var level = helper.getLevel();
        List<String> bad = new ArrayList<>();
        checkBoat(new CypressBoatEntity(BayouBluesEntities.CYPRESS_BOAT.get(), level),
                BayouBluesItems.CYPRESS_BOAT.get(), BayouBluesBlocks.CYPRESS_PLANKS.get(), bad);
        checkBoat(new FlowerBoatEntity(FlowerEntities.JACARANDA_BOAT.get(), level),
                FlowerItems.JACARANDA_BOAT.get(), FlowerBlocks.get("jacaranda_planks").get(), bad);
        checkBoat(new FlowerBoatEntity(FlowerEntities.REDBUD_BOAT.get(), level),
                FlowerItems.REDBUD_BOAT.get(), FlowerBlocks.get("redbud_planks").get(), bad);
        checkBoat(new HanamiBoatEntity(HanamiEntities.YAMAZAKURA_BOAT.get(), level),
                HanamiItems.YAMAZAKURA_BOAT.get(), HanamiBlocks.YAMAZAKURA_PLANKS.get(), bad);
        if (!bad.isEmpty()) helper.fail("船掉落不一致: " + bad);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 600)
    public void compatBeAndStemReplacementActive(GameTestHelper helper) {
        Block stem = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("minecraft", "mushroom_stem"));
        if (!(stem instanceof com.teamaurora.enhanced_mushrooms.common.block.MushroomStemBlock)) {
            helper.fail("minecraft:mushroom_stem 未被自家 MushroomStemBlock 替换: " + stem.getClass());
        }
        var cabinetType = vectorwing.farmersdelight.common.registry.ModBlockEntityTypes.CABINET.get();
        if (!cabinetType.isValid(com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks.MUSHROOM_CABINET.get().defaultBlockState())
                || !cabinetType.isValid(com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks.BROWN_MUSHROOM_CABINET.get().defaultBlockState())) {
            helper.fail("农夫乐事 cabinet BE validBlocks 缺少蘑菇柜子");
        }
        helper.succeed();
    }

    private static void checkBoat(FlowerBoatEntity boat, Item expectedDrop, ItemLike expectedPlank, List<String> bad) {
        if (boat.getDropItem() != expectedDrop) bad.add("drop " + boat.getType() + " -> " + boat.getDropItem());
        if (boat.getPlank() != expectedPlank) bad.add("plank " + boat.getType() + " -> " + boat.getPlank());
    }
}
