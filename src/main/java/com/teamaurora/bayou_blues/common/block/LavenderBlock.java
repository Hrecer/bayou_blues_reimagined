package com.teamaurora.bayou_blues.common.block;

import com.teamaurora.bayou_blues.core.registry.FlowerBlocks;
import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.ForgeHooks;

/**
 * 薰衣草：三阶段生长（AGE 0–2）。
 * <ul>
 *   <li>AGE 0 为矮模型，AGE 1–2 为高模型；</li>
 *   <li>age 2 → 高薰衣草必须种在砂土（coarse_dirt）上；age 0→1、1→2 直接生长；</li>
 *   <li>右键 AGE &gt; 1 收获 1 个薰衣草并重置到 AGE 0；</li>
 *   <li>手持骨粉时不响应（PASS，让骨粉的 useOn 接管催熟；否则 1.20.1 的 use() 先于 useOn()，
 *       会把成熟株直接收掉、骨粉永远催不熟）。</li>
 * </ul>
 * <p>上游 1.16.5 的属性是 age 0–2，但生长判断写成 {@code j<3} / {@code j==2}（AGE_3 语义），
 * 直接照搬会得到「满级还能骨粉」「age 1→2 反而要粗泥」。这里按 AGE_2 自洽语义重写，
 * 与 1.18 的修正一致。
 */
public class LavenderBlock extends BushBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;

    protected static final VoxelShape SHAPE_SMALL = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 6.0D, 14.0D);
    protected static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 14.0D, 14.0D);

    public LavenderBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(FlowerItems.LAVENDER.get());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AGE) == 0 ? SHAPE_SMALL : SHAPE;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // 上游是 age<3；AGE_2 最大 2，等价于恒真——满级（age 2）也要能 tick 才能长成高株
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (level.getRawBrightness(pos.above(), 0) < 9) {
            return;
        }
        if (!ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(14) == 0)) {
            return;
        }
        // 上游逻辑：age 0→1、1→2 直接生长；age 2 需下方粗泥且上方为空，才长成高薰衣草
        if (age < 2) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        } else if (level.getBlockState(pos.below()).is(Blocks.COARSE_DIRT)
                && level.isEmptyBlock(pos.above()) && FlowerBlocks.TALL_LAVENDER != null) {
            TallLavenderBlock tall = (TallLavenderBlock) FlowerBlocks.TALL_LAVENDER.get();
            net.minecraft.world.level.block.DoublePlantBlock.placeAt(level, tall.defaultBlockState(), pos, 2);
        } else {
            return;
        }
        ForgeHooks.onCropsGrowPost(level, pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int age = state.getValue(AGE);
        if (age <= 1) {
            return super.use(state, level, pos, player, hand, hit);
        }
        // 手持骨粉 → PASS，让 BoneMealItem.useOn 接管催熟。上游 1.16(mK=BONE_MEAL)/1.18 均如此；
        // 若误写成 SHEARS，1.20.1 的 use() 会先于 useOn() 把成熟株收掉，骨粉永远催不熟。
        if (player.getItemInHand(hand).is(Items.BONE_MEAL)) {
            return InteractionResult.PASS;
        }
        popResource(level, pos, new ItemStack(FlowerItems.LAVENDER.get(), 1));
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        level.setBlock(pos, state.setValue(AGE, 0), 2);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ── 骨粉 ──────────────────────────────────────────────────────────
    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        // 与上游一致：始终可骨粉（age<3，AGE_2 下恒真）
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        // 与上游一致：age 0/1 各升一级；age 2 且上方为空则长成高薰衣草
        if (state.getValue(AGE) == 2) {
            if (level.isEmptyBlock(pos.above()) && FlowerBlocks.TALL_LAVENDER != null) {
                TallLavenderBlock tall = (TallLavenderBlock) FlowerBlocks.TALL_LAVENDER.get();
                net.minecraft.world.level.block.DoublePlantBlock.placeAt(level, tall.defaultBlockState(), pos, 2);
            }
        } else {
            level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
        }
    }
}
