package com.teamaurora.bayou_blues.core;

import com.google.common.collect.ImmutableSet;
import com.teamaurora.bayou_blues.core.forge.ConditionalBiomeModifier;
import com.teamaurora.bayou_blues.core.forge.ConfigCondition;
import com.teamaurora.bayou_blues.core.forge.CopyFeaturesBiomeModifier;
import com.teamaurora.bayou_blues.core.other.BayouBluesCompat;
import com.teamaurora.bayou_blues.core.other.FlowerBoatDispenseBehavior;
import com.teamaurora.bayou_blues.core.other.FlowerCompat;
import com.teamaurora.bayou_blues.core.registry.*;
import com.teamaurora.bayou_blues.core.terrablender.BayouBluesTerraBlender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.Set;

@Mod(BayouBlues.MOD_ID)
public class BayouBlues {
    public static final String MOD_ID = "bayou_blues";
    public static final Logger LOGGER = LogManager.getLogger();

    public BayouBlues() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        IEventBus forgeEventBus = MinecraftForge.EVENT_BUS;

        software.bernie.geckolib.GeckoLib.initialize();

        BayouBluesBlocks.BLOCKS.register(modEventBus);
        BayouBluesBlocks.ITEMS.register(modEventBus);
        BayouBluesItems.ITEMS.register(modEventBus);
        BayouBluesBlocksBadlands.bootstrap();
        BayouBluesEntities.ENTITIES.register(modEventBus);
        BayouBluesBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        BayouBluesTabs.TABS.register(modEventBus);
        BayouBluesParticles.PARTICLES.register(modEventBus);
        BayouBluesEffects.EFFECTS.register(modEventBus);
        BayouBluesEffects.POTIONS.register(modEventBus);
        BayouBluesBlocks.registerCompatBlocks();
        BayouBluesFeatures.FEATURES.register(modEventBus);
        BayouBluesFeatures.TREE_DECORATORS.register(modEventBus);
        BayouBluesBiomes.BIOMES.register(modEventBus);
        ConditionalBiomeModifier.SERIALIZERS.register(modEventBus);
        CopyFeaturesBiomeModifier.SERIALIZERS.register(modEventBus);

        // ── 花田（原 Abundance，已并入）──────────────────────────────────
        FlowerBlocks.registerAll();
        FlowerBlocks.BLOCKS.register(modEventBus);
        FlowerBlocks.ITEMS.register(modEventBus);
        FlowerItems.ITEMS.register(modEventBus);
        FlowerBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        FlowerPoiTypes.POI_TYPES.register(modEventBus);
        FlowerEntities.ENTITIES.register(modEventBus);
        FlowerEffects.EFFECTS.register(modEventBus);
        FlowerEffects.POTIONS.register(modEventBus);
        FlowerSoundEvents.SOUND_EVENTS.register(modEventBus);
        FlowerFeatures.FEATURES.register(modEventBus);
        FlowerFeatures.TREE_DECORATOR_TYPES.register(modEventBus);
        FlowerTabs.TABS.register(modEventBus);

        // ── 开花橡树（原 Fruitful，已并入）──────────────────────────────────
        com.teamaurora.fruitful.core.registry.FruitfulBlocks.BLOCKS.register(modEventBus);
        com.teamaurora.fruitful.core.registry.FruitfulItems.ITEMS.register(modEventBus);
        com.teamaurora.fruitful.core.registry.FruitfulEffects.EFFECTS.register(modEventBus);
        com.teamaurora.fruitful.core.registry.FruitfulEntities.ENTITIES.register(modEventBus);
        com.teamaurora.fruitful.core.other.FruitfulBiomeModifier.SERIALIZERS.register(modEventBus);

        // ── 山樱森林（原 Hanami，已并入）──────────────────────────────────
        // H1：仅注册空 DR 骨架，不注册任何内容（H3 填充）。
        com.teamaurora.hanami.core.registry.HanamiBlocks.BLOCKS.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiBlocks.ITEMS.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiItems.ITEMS.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiEntities.ENTITIES.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiEffects.EFFECTS.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiEffects.POTIONS.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiFeatures.FEATURES.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiParticles.PARTICLES.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiTabs.TABS.register(modEventBus);
        com.teamaurora.hanami.common.world.gen.placement.HanamiPlacementModifiers.PLACEMENT_MODIFIER_TYPES.register(modEventBus);
        com.teamaurora.hanami.core.registry.HanamiBlockEntities.register();

        // ── 蘑菇（原 Enhanced Mushrooms，已并入）──────────────────────────
        // 单行入口，注册内容全在 EnhancedMushrooms.init() 内（等价性靠逐文件 diff 对拍 EM 源）。
        com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms.init(modEventBus);

        CraftingHelper.register(ConfigCondition.Serializer.INSTANCE);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BayouBluesConfig.COMMON_SPEC);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::onEntityAttributes);
        modEventBus.addListener(this::onSpawnPlacements);

        LOGGER.info("Bayou Blues initialized");
    }

    /** 注册实体属性（尖啸者：10 HP / 跟随 20 / 速度 0.25；山樱花：1 HP）。 */
    private void onEntityAttributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(FlowerEntities.SCREECHER.get(),
                com.teamaurora.bayou_blues.common.entity.living.Screecher.createScreecherAttributes().build());
        event.put(com.teamaurora.hanami.core.registry.HanamiEntities.YAMAZAKURA_BLOSSOM.get(),
                com.teamaurora.hanami.common.entity.YamazakuraBlossomEntity.createAttributes().build());
    }

    /**
     * 注册刷怪规则：尖啸者贴地生成、亮度≤0（同原版怪物）。
     * 注意：Screecher extends PathfinderMob（非 Monster），不能用 {@code Monster.checkMonsterSpawnRules}，
     * 故内联等价判定：难度≠和平 && 够黑 && checkMobSpawnRules。
     */
    private void onSpawnPlacements(net.minecraftforge.event.entity.SpawnPlacementRegisterEvent event) {
        event.register(FlowerEntities.SCREECHER.get(),
                net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, spawnType, pos, random) ->
                        level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                                && net.minecraft.world.entity.monster.Monster.isDarkEnoughToSpawn(level, pos, random)
                                && net.minecraft.world.entity.Mob.checkMobSpawnRules(type, level, spawnType, pos, random),
                net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BayouBluesCompat.registerCompostables();
            BayouBluesCompat.registerFlammables();
            BayouBluesCompat.replaceDarkOakGrower();
            BayouBluesBlocks.registerFlowerPots();
            BayouBluesEffects.registerBrewingRecipes();
            DispenserBlock.registerBehavior(BayouBluesItems.CYPRESS_BOAT.get(),
                    new FlowerBoatDispenseBehavior<>(() -> BayouBluesEntities.CYPRESS_BOAT.get(),
                            com.teamaurora.bayou_blues.common.entity.CypressBoatEntity::new));
            BayouBluesTerraBlender.register();
            registerSignBlockEntities();

            // ── 花田（原 Abundance，已并入）──────────────────────────────
            FlowerBlocks.registerFlowerPots();
            FlowerCompat.registerCompostables();
            FlowerCompat.registerFlammables();
            FlowerEffects.registerBrewingRecipes();
            DispenserBlock.registerBehavior(FlowerItems.JACARANDA_BOAT.get(), new FlowerBoatDispenseBehavior<>(() -> FlowerEntities.JACARANDA_BOAT.get(), com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity::new));
            DispenserBlock.registerBehavior(FlowerItems.REDBUD_BOAT.get(), new FlowerBoatDispenseBehavior<>(() -> FlowerEntities.REDBUD_BOAT.get(), com.teamaurora.bayou_blues.common.entity.FlowerBoatEntity::new));

            // ── 开花橡树（原 Fruitful，已并入）──────────────────────────────
            com.teamaurora.fruitful.core.other.FruitfulCompat.registerCompostables();

            // ── 山樱森林（原 Hanami，已并入）────────────────────────────────
            com.teamaurora.hanami.core.registry.HanamiBlocks.registerFlowerPots();
            com.teamaurora.hanami.core.Hanami.registerFlammables();
            com.teamaurora.hanami.core.Hanami.registerCompostables();
            com.teamaurora.hanami.core.Hanami.registerDispensers();
            com.teamaurora.hanami.core.registry.HanamiEffects.registerBrewingRecipes();

            // ── 蘑菇（原 Enhanced Mushrooms，已并入）──────────────────────
            com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms.commonSetup(event);
        });
    }

    /**
     * 把本模组的告示牌并入原版 BE 的 validBlocks，否则 BE 入区校验失败、告示牌不可用。
     * 先读后写：与 Quark 同样追加而非覆盖，双方执行顺序无关。
     * 立牌与挂牌必须分流：1.20.1 里 CeilingHangingSignBlock/WallHangingSignBlock 也 extends
     * SignBlock，只按 SignBlock 判定会把挂牌塞进 SIGN（原 Enhanced Mushrooms 并入后带挂牌，
     * 故在此一次性覆盖双方；宿主当前无挂牌，本次改写对现有内容等价）。
     */
    public static void registerSignBlockEntities() {
        Set<Block> signs = new HashSet<>();
        Set<Block> hanging = new HashSet<>();
        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
            if (id == null || !id.getNamespace().equals(MOD_ID)) {
                continue;
            }
            if (block instanceof StandingSignBlock || block instanceof WallSignBlock) {
                signs.add(block);
            } else if (block instanceof CeilingHangingSignBlock || block instanceof WallHangingSignBlock) {
                hanging.add(block);
            }
        }
        if (!signs.isEmpty()) {
            BlockEntityType.SIGN.validBlocks = ImmutableSet.<Block>builder()
                    .addAll(BlockEntityType.SIGN.validBlocks)
                    .addAll(signs)
                    .build();
        }
        if (!hanging.isEmpty()) {
            BlockEntityType.HANGING_SIGN.validBlocks = ImmutableSet.<Block>builder()
                    .addAll(BlockEntityType.HANGING_SIGN.validBlocks)
                    .addAll(hanging)
                    .build();
        }
    }

    public static ResourceLocation location(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
