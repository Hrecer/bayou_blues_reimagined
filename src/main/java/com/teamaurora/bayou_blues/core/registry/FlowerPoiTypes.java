package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashSet;
import java.util.Set;

/**
 * 兴趣点（POI）类型注册。
 *
 * <p>1.20.1 蜜蜂只能通过 POI 标签 {@code #minecraft:bee_home} 找到蜂箱
 * （{@code Bee#findNearbyHivesWithSpace}）。原版只为 {@code Blocks.BEEHIVE} 登记了
 * {@code minecraft:beehive} 这个 POI 类型，模组的三个蜂箱方块状态不在其中，导致蜜蜂
 * 永远找不到它们当窝。这里为三个蜂箱补一个 POI 类型，并由
 * {@code data/minecraft/tags/point_of_interest_type/bee_home.json} 把它并入
 * {@code #minecraft:bee_home}。
 *
 * <p>三个蜂箱仅在装有 Buzzier Bees 时注册；未装时对应字段为 null，收集结果为空集，
 * 注册一个空 POI 类型无副作用（原版 record 允许空 matchingStates）。
 */
public final class FlowerPoiTypes {

    private FlowerPoiTypes() {}

    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, BayouBlues.MOD_ID);

    public static final RegistryObject<PoiType> BEEHIVE = POI_TYPES.register("beehive",
            () -> new PoiType(collectBeehiveStates(), 0, 1));

    private static Set<BlockState> collectBeehiveStates() {
        Set<BlockState> states = new HashSet<>();
        addStates(states, BayouBluesBlocks.CYPRESS_BEEHIVE);
        addStates(states, FlowerBlocks.JACARANDA_BEEHIVE);
        addStates(states, FlowerBlocks.REDBUD_BEEHIVE);
        addStates(states, com.teamaurora.hanami.core.registry.HanamiBlocks.YAMAZAKURA_BEEHIVE);
        return states;
    }

    private static void addStates(Set<BlockState> out, RegistryObject<Block> beehive) {
        if (beehive != null) {
            out.addAll(beehive.get().getStateDefinition().getPossibleStates());
        }
    }
}
