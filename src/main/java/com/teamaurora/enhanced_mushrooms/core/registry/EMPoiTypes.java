package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import com.teamaurora.enhanced_mushrooms.core.util.EMUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashSet;
import java.util.Set;

public class EMPoiTypes {
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, EnhancedMushrooms.MOD_ID);

    public static RegistryObject<PoiType> BEEHIVE;

    // PoiType 是 record，状态集为空的实例彼此相等；无蜂巢时若仍注册，会与 Blueprint 的同型空 POI 撞成“同一对象双名字”而阻断启动。
    public static void register(IEventBus bus) {
        if (EMUtil.compatLoaded(CompatMods.BUZZIER_BEES)) {
            BEEHIVE = POI_TYPES.register("mushroom_beehive", EMPoiTypes::collectBeehiveStates);
        }
        POI_TYPES.register(bus);
    }

    private static PoiType collectBeehiveStates() {
        Set<BlockState> states = new HashSet<>();
        addStates(states, EMBlocks.MUSHROOM_BEEHIVE);
        addStates(states, EMBlocks.BROWN_MUSHROOM_BEEHIVE);
        addStates(states, EMBlocks.GLOWSHROOM_BEEHIVE);
        return new PoiType(states, 0, 1);
    }

    private static void addStates(Set<BlockState> out, RegistryObject<Block> beehive) {
        if (beehive != null) {
            out.addAll(beehive.get().getStateDefinition().getPossibleStates());
        }
    }
}
