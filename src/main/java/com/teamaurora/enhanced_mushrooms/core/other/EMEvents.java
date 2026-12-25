package com.teamaurora.enhanced_mushrooms.core.other;

import com.teamaurora.bayou_blues.core.BayouBluesConfig;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = EnhancedMushrooms.MOD_ID)
public class EMEvents {
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide || event.isCanceled() || event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY) {
            return;
        }
        if (!BayouBluesConfig.COMMON.capsStrippable.get()) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Block glowCap = ForgeRegistries.BLOCKS.getValue(ResourceLocation.fromNamespaceAndPath("quark", "glow_shroom_block"));
        boolean isGlowCap = glowCap != null && state.is(glowCap);
        if (!state.is(Blocks.RED_MUSHROOM_BLOCK) && !state.is(Blocks.BROWN_MUSHROOM_BLOCK) && !isGlowCap) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AxeItem)) {
            return;
        }

        BlockState stripped = state
                .setValue(HugeMushroomBlock.DOWN, false)
                .setValue(HugeMushroomBlock.UP, false)
                .setValue(HugeMushroomBlock.NORTH, false)
                .setValue(HugeMushroomBlock.SOUTH, false)
                .setValue(HugeMushroomBlock.EAST, false)
                .setValue(HugeMushroomBlock.WEST, false);
        if (state.equals(stripped)) {
            return;
        }

        level.setBlock(pos, stripped, Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
        Player player = event.getEntity();
        if (!player.isCreative()) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
        }
        player.swing(event.getHand());
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (event.getName().equals(ResourceLocation.fromNamespaceAndPath("quark", "blocks/glow_shroom_stem"))) {
            Block stem = ForgeRegistries.BLOCKS.getValue(ResourceLocation.fromNamespaceAndPath("quark", "glow_shroom_stem"));
            if (stem != null) {
                event.setTable(LootTable.lootTable()
                        .setRandomSequence(event.getName())
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(LootItem.lootTableItem(stem)))
                        .build());
            }
        }
    }
}
