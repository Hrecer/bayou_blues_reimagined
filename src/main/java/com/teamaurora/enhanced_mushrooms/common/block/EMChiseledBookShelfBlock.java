package com.teamaurora.enhanced_mushrooms.common.block;

import com.teamaurora.enhanced_mushrooms.common.blockentity.EMChiseledBookShelfBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class EMChiseledBookShelfBlock extends ChiseledBookShelfBlock {
    public EMChiseledBookShelfBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EMChiseledBookShelfBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        if (!(level.getBlockEntity(pos) instanceof ChiseledBookShelfBlockEntity shelf)) {
            return InteractionResult.PASS;
        }
        Vec2 hit = getRelativeHitCoordinatesForFace(result, state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING));
        if (hit == null) {
            return InteractionResult.PASS;
        }
        int slot = getHitSlot(hit);
        if (state.getValue(SLOT_OCCUPIED_PROPERTIES.get(slot))) {
            removeBook(level, pos, player, shelf, slot);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ItemTags.BOOKSHELF_BOOKS)) {
            addBook(level, pos, player, shelf, stack, slot);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.CONSUME;
    }

    public int getHitSlot(Vec2 vec2) {
        int row = vec2.y >= 0.5F ? 0 : 1;
        return getSection(vec2.x) + row * 3;
    }

    private static int getSection(float x) {
        if (x < 0.375F) return 0;
        return x < 0.6875F ? 1 : 2;
    }

    private static Vec2 getRelativeHitCoordinatesForFace(BlockHitResult result, Direction facing) {
        Direction direction = result.getDirection();
        if (facing != direction) return null;
        BlockPos pos = result.getBlockPos().relative(direction);
        Vec3 vec3 = result.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        return switch (direction) {
            case NORTH -> new Vec2((float) (1.0D - vec3.x), (float) vec3.y);
            case SOUTH -> new Vec2((float) vec3.x, (float) vec3.y);
            case WEST -> new Vec2((float) vec3.z, (float) vec3.y);
            case EAST -> new Vec2((float) (1.0D - vec3.z), (float) vec3.y);
            default -> null;
        };
    }

    private static void addBook(Level level, BlockPos pos, Player player, ChiseledBookShelfBlockEntity shelf, ItemStack stack, int slot) {
        if (level.isClientSide) return;
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        SoundEvent sound = stack.is(Items.ENCHANTED_BOOK) ? SoundEvents.CHISELED_BOOKSHELF_INSERT_ENCHANTED : SoundEvents.CHISELED_BOOKSHELF_INSERT;
        shelf.setItem(slot, stack.split(1));
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (player.isCreative()) stack.grow(1);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void removeBook(Level level, BlockPos pos, Player player, ChiseledBookShelfBlockEntity shelf, int slot) {
        if (level.isClientSide) return;
        ItemStack book = shelf.removeItem(slot, 1);
        SoundEvent sound = book.is(Items.ENCHANTED_BOOK) ? SoundEvents.CHISELED_BOOKSHELF_PICKUP_ENCHANTED : SoundEvents.CHISELED_BOOKSHELF_PICKUP;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (!player.getInventory().add(book)) player.drop(book, false);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }
}
