package com.teamaurora.bayou_blues.common.block;

import com.teamaurora.bayou_blues.core.registry.FlowerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 咖啡灌木。4 阶段作物，结构与 {@link net.minecraft.world.level.block.BeetrootBlock} 完全一致
 * （原版唯一的 4 阶段 {@link CropBlock} 子类），贴图取自 1.18 上游遗留的
 * {@code coffee_shrub_0~3.png}。
 *
 * <p><b>为什么继承 {@link CropBlock} 而不做右键采收</b>：原版作物（小麦/胡萝卜/甜菜）全部靠
 * <b>破坏方块</b>掉落，{@code CropBlock} 里根本没有 {@code use()} 方法。照抄这一行为，
 * 咖啡灌木就是"原版作物"而不是"甜浆果那类可反复采的灌木"。
 *
 * <p>因此以下行为全部免费继承，无需自己写：
 * <ul>
 *   <li>{@code mayPlaceOn} → 只认耕地（{@code CropBlock.java:38}）</li>
 *   <li>{@code randomTick} + {@code getGrowthSpeed} → 湿润耕地 3 倍速</li>
 *   <li>{@code isRandomlyTicking} → 成熟后停止 tick</li>
 *   <li>骨粉 → {@code Mth.nextInt(2, 5)} 阶段</li>
 *   <li>未熟破坏掉种子（靠 {@code getBaseSeedId}）</li>
 * </ul>
 *
 * <p><b>必须覆写 {@link #createBlockStateDefinition}</b>：父类默认注册的是 {@code AGE_7}（8 阶段），
 * 我们只有 4 张贴图，必须换成 {@code AGE_3}。
 */
public class CoffeeShrubBlock extends CropBlock {

    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    /** 4 个生长阶段的高度盒，逐级变高（对应 4 张贴图的覆盖率 8.2%→21.1%→35.5%→44.1%）。 */
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(2.0D, 0.0D, 2.0D, 14.0D, 5.0D, 14.0D),
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D)};

    public CoffeeShrubBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    /** 未熟破坏时掉落的"种子"——喂给战利品表的 otherwise 分支与中键取物。 */
    @Override
    protected ItemLike getBaseSeedId() {
        return FlowerItems.COFFEE_SEEDS.get();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[this.getAge(state)];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    /** 甜菜用 {@code nextInt(3) != 0} 跳过 2/3 的 tick 来放慢生长；咖啡生长更慢一些，取 1/2。 */
    @Override
    public void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos,
                           net.minecraft.util.RandomSource random) {
        if (random.nextInt(2) != 0) {
            super.randomTick(state, level, pos, random);
        }
    }

    /** 骨粉增幅也取甜菜的 1/3，避免 4 阶段作物被骨粉一步催熟。 */
    @Override
    protected int getBonemealAgeIncrease(net.minecraft.world.level.Level level) {
        return Math.max(1, super.getBonemealAgeIncrease(level) / 3);
    }
}