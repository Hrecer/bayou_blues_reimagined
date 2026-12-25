package com.teamaurora.enhanced_mushrooms.core.registry;

import com.teamaurora.bayou_blues.core.other.CompatMods;
import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import static com.teamaurora.enhanced_mushrooms.core.registry.EMBlocks.*;

public class EMCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EnhancedMushrooms.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = CREATIVE_TABS.register("enhanced_mushrooms", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.enhanced_mushrooms"))
            .icon(() -> new ItemStack(EMItems.MUSHROOM_STEM.get()))
            .displayItems((parameters, output) -> {
                output.accept(MUSHROOM_HYPHAE.get());
                output.accept(STRIPPED_MUSHROOM_STEM.get());
                output.accept(STRIPPED_MUSHROOM_HYPHAE.get());
                output.accept(MUSHROOM_PLANKS.get());
                output.accept(VERTICAL_MUSHROOM_PLANKS.get());
                output.accept(MUSHROOM_BOARDS.get());
                output.accept(MUSHROOM_STAIRS.get());
                output.accept(MUSHROOM_SLAB.get());
                output.accept(MUSHROOM_VERTICAL_SLAB.get());
                output.accept(MUSHROOM_POST.get());
                output.accept(STRIPPED_MUSHROOM_POST.get());
                output.accept(MUSHROOM_FENCE.get());
                output.accept(MUSHROOM_FENCE_GATE.get());
                output.accept(MUSHROOM_DOOR.get());
                output.accept(MUSHROOM_TRAPDOOR.get());
                output.accept(MUSHROOM_PRESSURE_PLATE.get());
                output.accept(MUSHROOM_BUTTON.get());
                output.accept(MUSHROOM_LADDER.get());
                if (MUSHROOM_BEEHIVE != null) output.accept(MUSHROOM_BEEHIVE.get());
                output.accept(MUSHROOM_BOOKSHELF.get());
                output.accept(CHISELED_MUSHROOM_BOOKSHELF.get());
                output.accept(MUSHROOM_SIGNS.getFirst().get());
                output.accept(MUSHROOM_HANGING_SIGNS.getFirst().get());
                output.accept(MUSHROOM_CHEST.get());
                output.accept(TRAPPED_MUSHROOM_CHEST.get());
                output.accept(MUSHROOM_CABINET.get());

                // 棕色菌杆原表漏收：它是整套棕色菌木料的原料，放段首凑成 杆→肉→去皮杆→去皮肉
                output.accept(BROWN_MUSHROOM_STEM.get());
                output.accept(BROWN_MUSHROOM_HYPHAE.get());
                output.accept(STRIPPED_BROWN_MUSHROOM_STEM.get());
                output.accept(STRIPPED_BROWN_MUSHROOM_HYPHAE.get());
                output.accept(BROWN_MUSHROOM_PLANKS.get());
                output.accept(VERTICAL_BROWN_MUSHROOM_PLANKS.get());
                output.accept(BROWN_MUSHROOM_STAIRS.get());
                output.accept(BROWN_MUSHROOM_SLAB.get());
                output.accept(BROWN_MUSHROOM_VERTICAL_SLAB.get());
                output.accept(BROWN_MUSHROOM_POST.get());
                output.accept(STRIPPED_BROWN_MUSHROOM_POST.get());
                output.accept(BROWN_MUSHROOM_FENCE.get());
                output.accept(BROWN_MUSHROOM_FENCE_GATE.get());
                output.accept(BROWN_MUSHROOM_DOOR.get());
                output.accept(BROWN_MUSHROOM_TRAPDOOR.get());
                output.accept(BROWN_MUSHROOM_PRESSURE_PLATE.get());
                output.accept(BROWN_MUSHROOM_BUTTON.get());
                output.accept(BROWN_MUSHROOM_LADDER.get());
                if (BROWN_MUSHROOM_BEEHIVE != null) output.accept(BROWN_MUSHROOM_BEEHIVE.get());
                output.accept(BROWN_MUSHROOM_BOOKSHELF.get());
                output.accept(BROWN_MUSHROOM_SIGNS.getFirst().get());
                output.accept(BROWN_MUSHROOM_CHEST.get());
                output.accept(TRAPPED_BROWN_MUSHROOM_CHEST.get());
                output.accept(BROWN_MUSHROOM_CABINET.get());

                output.accept(GLOWSHROOM_HYPHAE.get());
                output.accept(STRIPPED_GLOWSHROOM_STEM.get());
                output.accept(STRIPPED_GLOWSHROOM_HYPHAE.get());
                output.accept(GLOWSHROOM_PLANKS.get());
                output.accept(VERTICAL_GLOWSHROOM_PLANKS.get());
                output.accept(GLOWSHROOM_STAIRS.get());
                output.accept(GLOWSHROOM_SLAB.get());
                output.accept(GLOWSHROOM_VERTICAL_SLAB.get());
                output.accept(GLOWSHROOM_POST.get());
                output.accept(STRIPPED_GLOWSHROOM_POST.get());
                output.accept(GLOWSHROOM_FENCE.get());
                output.accept(GLOWSHROOM_FENCE_GATE.get());
                output.accept(GLOWSHROOM_DOOR.get());
                output.accept(GLOWSHROOM_TRAPDOOR.get());
                output.accept(GLOWSHROOM_PRESSURE_PLATE.get());
                output.accept(GLOWSHROOM_BUTTON.get());
                output.accept(GLOWSHROOM_LADDER.get());
                if (GLOWSHROOM_BEEHIVE != null) output.accept(GLOWSHROOM_BEEHIVE.get());
                output.accept(GLOWSHROOM_BOOKSHELF.get());
                output.accept(GLOWSHROOM_SIGNS.getFirst().get());
                output.accept(GLOWSHROOM_CHEST.get());
                output.accept(TRAPPED_GLOWSHROOM_CHEST.get());

                if (BayouBluesConfig.COMMON.foodObtainable.get()) {
                    output.accept(EMItems.ROASTED_MUSHROOMS.get());
                    output.accept(EMItems.BEEF_STEW.get());
                }

                output.accept(EMItems.MUSHROOM_BOAT.getFirst().get());
                output.accept(EMItems.MUSHROOM_BOAT.getSecond().get());
                if (ModList.get().isLoaded(CompatMods.BOATLOAD)) {
                    output.accept(EMItems.MUSHROOM_FURNACE_BOAT.get());
                    output.accept(EMItems.LARGE_MUSHROOM_BOAT.get());
                }
                output.accept(EMItems.BROWN_MUSHROOM_BOAT.get());
                output.accept(EMItems.GLOWSHROOM_BOAT.get());
            })
            .build());
}
