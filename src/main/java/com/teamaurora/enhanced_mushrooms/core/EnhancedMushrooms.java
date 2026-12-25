package com.teamaurora.enhanced_mushrooms.core;

import com.teamaurora.bayou_blues.core.BayouBlues;
import com.teamaurora.enhanced_mushrooms.core.other.EMCompat;
import com.teamaurora.enhanced_mushrooms.core.other.EMData;
import com.teamaurora.enhanced_mushrooms.core.other.EMEvents;
import com.teamaurora.enhanced_mushrooms.core.other.conditions.EMFoodRecipeCondition;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlockEntities;
import com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks;
import com.teamaurora.enhanced_mushrooms.core.registry.EMCreativeTabs;
import com.teamaurora.enhanced_mushrooms.core.registry.EMEntities;
import com.teamaurora.enhanced_mushrooms.core.registry.EMItems;
import com.teamaurora.enhanced_mushrooms.core.registry.EMPoiTypes;
import com.teamaurora.enhanced_mushrooms.core.util.EMRegistry;
import com.teamaurora.enhanced_mushrooms.core.util.EMRegistryBoats;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 原 Enhanced Mushrooms 的 @Mod 主类，并入后按 D3 降级为常量与注册器持有类：
 * {@code @Mod} 与构造器已摘除，接线由宿主 {@code BayouBlues} 调用 {@link #init(IEventBus)}
 * 与 {@link #commonSetup(FMLCommonSetupEvent)} 完成（E3 落地，本批只搬运不接线）。
 *
 * <p>VANILLA_HELPER 仍是 {@code minecraft} 命名空间——这是 D1 例外清单第①条，
 * 被接管的原版菌柄必须留在原版命名空间，不许改成 bayou_blues。
 */
public class EnhancedMushrooms {
    public static final String MOD_ID = BayouBlues.MOD_ID;
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static final EMRegistry REGISTRY_HELPER = new EMRegistry(MOD_ID);
    public static final EMRegistry VANILLA_HELPER = new EMRegistry("minecraft");

    private EnhancedMushrooms() {}

    /** 原构造器体逐行保留；已摘的两条：registerConfig(EMConfig) 键并入 BayouBluesConfig（D4）、dataSetup 按 P1 冻结删除。 */
    public static void init(IEventBus bus) {
        MinecraftForge.EVENT_BUS.addListener(EMEvents::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(EMEvents::onLootTableLoad);
        CraftingHelper.register(new EMFoodRecipeCondition.Serializer());

        EMBlocks.registerCompat();
        EMBlockEntities.registerBeehives();
        EMItems.init();

        EMCreativeTabs.CREATIVE_TABS.register(bus);
        EMBlockEntities.BLOCK_ENTITIES.register(bus);
        EMEntities.ENTITIES.register(bus);
        EMPoiTypes.register(bus);
        REGISTRY_HELPER.register(bus);
        VANILLA_HELPER.register(bus);

        bus.addListener(EnhancedMushrooms::commonSetup);
    }

    /** 原 commonSetup 的 enqueueWork 体；registerSignBlockEntities 已并入宿主 validBlocks 单点（R2 去重）。 */
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EMCompat.registerCompat();
            EMData.registerCompostables();
            EMRegistryBoats.registerDispenserBehaviors();
        });
    }
}
