package com.teamaurora.hanami.common.block;

import com.teamaurora.fruitful.core.registry.FruitfulEffects;
import com.teamaurora.hanami.core.registry.HanamiEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 黑森林蛋糕：14 片（BITES 0..13），每吃一片按"不稳/滋养"等级计算饥饿与饱和，
 * 并叠一层"不益"；比较器按 {@code (13-bites)*15/13} 输出。
 *
 * <p>逐行照 1.16 {@code BlackForestGateauBlock}，仅 API 迁移。
 *
 * <p>「滋养 nourishing」已并入 Fruitful「维持 sustaining」（D14 / §5.12），故这里改读
 * {@link FruitfulEffects#SUSTAINING}。因维持可达 II 级（烤苹果），每片加成上限相应从 +2
 * 提升到 +4（用户已确认接受，见 §5.12 数值项）。
 */
public class BlackForestGateauBlock extends Block {
    public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, 13);
    protected static final VoxelShape[] SHAPES = new VoxelShape[]{
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(2.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(3.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(4.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(5.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(6.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(7.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(8.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(9.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(10.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(11.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(12.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(13.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D),
            Block.box(14.0D, 0.0D, 1.0D, 15.0D, 15.0D, 15.0D)
    };

    public BlackForestGateauBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(BITES)];
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            ItemStack stack = player.getItemInHand(hand);
            if (this.eat(level, pos, state, player).consumesAction()) {
                return InteractionResult.SUCCESS;
            }
            if (stack.isEmpty()) {
                return InteractionResult.CONSUME;
            }
        }
        return this.eat(level, pos, state, player);
    }

    private InteractionResult eat(LevelAccessor level, BlockPos pos, BlockState state, Player player) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }
        player.awardStat(Stats.EAT_CAKE_SLICE);

        int amplifierUnsalutary = player.hasEffect(HanamiEffects.UNSALUTARY.get())
                ? player.getEffect(HanamiEffects.UNSALUTARY.get()).getAmplifier() : -1;
        int amplifierNourishing = player.hasEffect(FruitfulEffects.SUSTAINING.get())
                ? player.getEffect(FruitfulEffects.SUSTAINING.get()).getAmplifier() : -1;

        player.getFoodData().eat(
                Math.max(6 - 2 * (amplifierUnsalutary + 1) + 2 * (amplifierNourishing + 1), 0),
                Math.max(0.3F - 0.2F * (amplifierUnsalutary + 1) + 0.2F * (amplifierNourishing + 1), 0));

        MobEffect unsalutary = HanamiEffects.UNSALUTARY.get();
        player.removeEffect(unsalutary);
        player.addEffect(new MobEffectInstance(unsalutary, 1600,
                amplifierUnsalutary < 9 ? amplifierUnsalutary + 1 : 9, false, false, true));

        int bites = state.getValue(BITES);
        if (bites < 13) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        return facing == Direction.DOWN && !state.canSurvive(level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BITES);
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return (13 - state.getValue(BITES)) * 15 / 13;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }
}
