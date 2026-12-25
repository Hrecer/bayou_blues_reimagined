package com.teamaurora.bayou_blues.gametest;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.google.gson.GsonBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@GameTestHolder("bayou_blues")
@PrefixGameTestTemplate(false)
public class RefactorParityExport {

    @GameTest(template = "empty", timeoutTicks = 600)
    public void exportParitySnapshot(GameTestHelper helper) {
        String out = System.getenv("PARITY_EXPORT");
        if (out == null || out.isEmpty()) {
            helper.succeed();
            return;
        }
        try {
            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("loadedBuzzierBees", ModList.get().isLoaded(CompatMods.BUZZIER_BEES));

            List<String> blockOrder = new ArrayList<>();
            Map<String, String> blockClasses = new TreeMap<>();
            for (var e : BuiltInRegistries.BLOCK.entrySet()) {
                String ns = e.getKey().location().getNamespace();
                String id = e.getKey().location().toString();
                if ("bayou_blues".equals(ns)) {
                    blockOrder.add(id);
                    blockClasses.put(id, e.getValue().getClass().getName());
                }
            }
            snap.put("bayouBlockOrder", blockOrder);
            snap.put("bayouBlockClasses", blockClasses);
            Block stem = BuiltInRegistries.BLOCK.get(new ResourceLocation("minecraft", "mushroom_stem"));
            snap.put("vanillaMushroomStemBlockClass", stem.getClass().getName());

            List<List<Object>> items = new ArrayList<>();
            for (var e : BuiltInRegistries.ITEM.entrySet()) {
                String ns = e.getKey().location().getNamespace();
                String id = e.getKey().location().toString();
                if ("bayou_blues".equals(ns) || id.equals("minecraft:mushroom_stem")) {
                    Item item = e.getValue();
                    int food = item.getFoodProperties() != null ? item.getFoodProperties().getNutrition() : -1;
                    int burn;
                    try {
                        Integer b = item.getBurnTime(new ItemStack(item), null);
                        burn = b == null ? -1 : b;
                    } catch (Exception ex) {
                        burn = -999;
                    }
                    items.add(List.of(id, item.getClass().getName(), burn, item.getMaxStackSize(), food));
                }
            }
            snap.put("itemEntriesInOrder", items);

            Map<String, List<String>> beTypes = new TreeMap<>();
            for (var e : BuiltInRegistries.BLOCK_ENTITY_TYPE.entrySet()) {
                String ns = e.getKey().location().getNamespace();
                String path = e.getKey().location().getPath();
                if ("bayou_blues".equals(ns)
                        || (ns.equals("minecraft") && (path.equals("sign") || path.equals("hanging_sign") || path.equals("chest") || path.equals("trapped_chest")))
                        || path.equals("cabinet")) {
                    List<String> valids = new ArrayList<>();
                    for (Block b : e.getValue().validBlocks) {
                        valids.add(BuiltInRegistries.BLOCK.getKey(b).toString());
                    }
                    if (!ns.equals("bayou_blues")) java.util.Collections.sort(valids);
                    beTypes.put(e.getKey().location().toString(), valids);
                }
            }
            snap.put("blockEntityValidBlocks", beTypes);

            Map<String, String> entities = new TreeMap<>();
            for (var e : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
                if ("bayou_blues".equals(e.getKey().location().getNamespace())) {
                    entities.put(e.getKey().location().toString(), e.getValue().toString());
                }
            }
            snap.put("entityTypes", entities);

            List<String> woods = new ArrayList<>();
            WoodType.values().forEach(wt -> woods.add(wt.name()));
            snap.put("woodTypes", woods);

            Map<String, List<String>> tabs = new TreeMap<>();
            for (var e : BuiltInRegistries.CREATIVE_MODE_TAB.entrySet()) {
                if ("bayou_blues".equals(e.getKey().location().getNamespace())) {
                    List<String> contents = new ArrayList<>();
                    try {
                        CreativeModeTab tab = e.getValue();
                        for (ItemStack stack : tab.getDisplayItems()) {
                            contents.add(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                        }
                        if (contents.isEmpty()) {
                            Field gf = CreativeModeTab.class.getDeclaredField("displayItemsGenerator");
                            gf.setAccessible(true);
                            Object gen = gf.get(tab);
                            Class<?> paramsCls = Class.forName("net.minecraft.world.item.CreativeModeTab$ItemDisplayParameters");
                            Class<?> outCls = Class.forName("net.minecraft.world.item.CreativeModeTab$Output");
                            Object outProxy = java.lang.reflect.Proxy.newProxyInstance(
                                    RefactorParityExport.class.getClassLoader(),
                                    new Class<?>[]{outCls},
                                    (proxy, m, args) -> {
                                        if (args[0] instanceof ItemStack s) contents.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
                                        else if (args[0] instanceof net.minecraft.world.level.ItemLike il) contents.add(BuiltInRegistries.ITEM.getKey(il.asItem()).toString());
                                        return null;
                                    });
                            java.lang.reflect.Method m = gen.getClass().getDeclaredMethod("accept", paramsCls, outCls);
                            m.setAccessible(true);
                            m.invoke(gen, null, outProxy);
                        }
                    } catch (Throwable t) {
                        contents.add("ERROR:" + t);
                    }
                    tabs.put(e.getKey().location().toString(), contents);
                }
            }
            snap.put("creativeTabsInOrder", tabs);

            Map<String, Float> compost = new TreeMap<>();
            for (Field f : ComposterBlock.class.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    Object v = f.get(null);
                    if (v instanceof Map<?, ?> m) {
                        for (var en : m.entrySet()) {
                            if (en.getKey() instanceof Item item) {
                                ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
                                if ("bayou_blues".equals(key.getNamespace()) && en.getValue() instanceof Float fl) {
                                    compost.put(key.toString(), fl);
                                }
                            }
                        }
                    }
                }
            }
            snap.put("compostables", compost);

            List<String> biomes = new ArrayList<>();
            for (var e : helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).entrySet()) {
                if ("bayou_blues".equals(e.getKey().location().getNamespace())) biomes.add(e.getKey().location().toString());
            }
            java.util.Collections.sort(biomes);
            snap.put("biomes", biomes);

            List<String> effects = new ArrayList<>();
            for (var e : BuiltInRegistries.MOB_EFFECT.entrySet()) {
                if ("bayou_blues".equals(e.getKey().location().getNamespace())) effects.add(e.getKey().location().toString());
            }
            snap.put("effects", effects);

            List<String> potions = new ArrayList<>();
            for (var e : BuiltInRegistries.POTION.entrySet()) {
                if ("bayou_blues".equals(e.getKey().location().getNamespace())) potions.add(e.getKey().location().toString());
            }
            snap.put("potions", potions);

            try (FileWriter w = new FileWriter(out)) {
                w.write(new GsonBuilder().setPrettyPrinting().create().toJson(snap));
            }
            helper.succeed();
        } catch (Throwable t) {
            helper.fail("导出快照失败: " + t);
        }
    }
}
