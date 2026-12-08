package com.teamaurora.hanami.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 锦鲤池（照 1.16 {@code KoiPondFeature} 逐行重写，方案 §5.1）。
 *
 * <p>Y≤63 直接失败；8 个子池各 20%；花 25% 整池共用一种；鱼 1~3 条全在中心点，
 * variant 三选一（65536 / 117441280 / 117441536）、持久化。
 */
public class KoiPondFeature extends Feature<NoneFeatureConfiguration> {

    private static final BlockState BAMBOO_BASE = Blocks.BAMBOO.defaultBlockState()
            .setValue(BambooStalkBlock.AGE, 1)
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)
            .setValue(BambooStalkBlock.STAGE, 0);
    private static final BlockState BAMBOO_LARGE_LEAVES = BAMBOO_BASE
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE)
            .setValue(BambooStalkBlock.STAGE, 1);
    private static final BlockState BAMBOO_SMALL_LEAVES = BAMBOO_BASE
            .setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL)
            .setValue(BambooStalkBlock.STAGE, 1);

    public KoiPondFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel world = context.level();
        BlockPos pos = context.origin();
        RandomSource rand = context.random();

        int poolChance = 4;
        boolean pond1 = rand.nextInt(20) < poolChance;
        boolean pond2 = rand.nextInt(20) < poolChance;
        boolean pond3 = rand.nextInt(20) < poolChance;
        boolean pond4 = rand.nextInt(20) < poolChance;
        boolean pond5 = rand.nextInt(20) < poolChance;
        boolean pond6 = rand.nextInt(20) < poolChance;
        boolean pond7 = rand.nextInt(20) < poolChance;
        boolean pond8 = rand.nextInt(20) < poolChance;

        if (pos.getY() <= 63) return false;

        if (!checkPondLoc(world, pos)) return false;
        if (pond1 && !checkPondLoc(world, pos.offset(3, 0, 1))) pond1 = false;
        if (pond2 && !checkPondLoc(world, pos.offset(3, 0, -1))) pond2 = false;
        if (pond3 && !checkPondLoc(world, pos.offset(-3, 0, 1))) pond3 = false;
        if (pond4 && !checkPondLoc(world, pos.offset(-3, 0, -1))) pond4 = false;
        if (pond5 && !checkPondLoc(world, pos.offset(1, 0, 3))) pond5 = false;
        if (pond6 && !checkPondLoc(world, pos.offset(-1, 0, 3))) pond6 = false;
        if (pond7 && !checkPondLoc(world, pos.offset(1, 0, -3))) pond7 = false;
        if (pond8 && !checkPondLoc(world, pos.offset(-1, 0, -3))) pond8 = false;

        boolean flowers = (rand.nextInt(4) == 0);

        int flowerType = rand.nextInt(5);

        BlockState flower;
        if (flowerType == 0) {
            flower = Blocks.ALLIUM.defaultBlockState();
        } else if (flowerType == 1) {
            flower = Blocks.PINK_TULIP.defaultBlockState();
        } else if (flowerType == 2) {
            flower = Blocks.WHITE_TULIP.defaultBlockState();
        } else if (flowerType == 3) {
            flower = HanamiBlocks.AZALEA_BUSH.get().defaultBlockState();
        } else {
            if (rand.nextBoolean()) {
                flower = Blocks.ORANGE_TULIP.defaultBlockState();
            } else {
                flower = Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
            }
        }

        placePondAt(world, pos, rand, flowers, flower);
        if (pond1) placePondAt(world, pos.offset(3, 0, 1), rand, flowers, flower);
        if (pond2) placePondAt(world, pos.offset(3, 0, -1), rand, flowers, flower);
        if (pond3) placePondAt(world, pos.offset(-3, 0, 1), rand, flowers, flower);
        if (pond4) placePondAt(world, pos.offset(-3, 0, -1), rand, flowers, flower);
        if (pond5) placePondAt(world, pos.offset(1, 0, 3), rand, flowers, flower);
        if (pond6) placePondAt(world, pos.offset(-1, 0, 3), rand, flowers, flower);
        if (pond7) placePondAt(world, pos.offset(1, 0, -3), rand, flowers, flower);
        if (pond8) placePondAt(world, pos.offset(-1, 0, -3), rand, flowers, flower);

        int numFish = rand.nextInt(3) + 1;
        for (int i = 0; i < numFish; i++) {
            TropicalFish fish = new TropicalFish(EntityType.TROPICAL_FISH, world.getLevel());
            fish.setPos(pos.getX(), pos.getY(), pos.getZ());
            int variantIndx = rand.nextInt(3);
            int variant;
            if (variantIndx == 0) {
                variant = 65536;
            } else if (variantIndx == 1) {
                variant = 117441280;
            } else {
                variant = 117441536;
            }
            CompoundTag fishNbt = new CompoundTag();
            fishNbt.putInt("BucketVariantTag", variant);
            // 1.20.1 只在 MobSpawnType.BUCKET 分支读 BucketVariantTag（1.16 是只要 NBT 里
            // 有该键就生效，与 spawn reason 无关）。用 NATURAL 会让三种指定花纹全部退化为
            // 随机花纹，故按原版"从桶里放出"的语义传 BUCKET。
            fish.finalizeSpawn(world, world.getCurrentDifficultyAt(pos), MobSpawnType.BUCKET, null, fishNbt);
            fish.setPersistenceRequired();
            world.addFreshEntity(fish);
        }
        return true;
    }

    private boolean checkPondLoc(WorldGenLevel world, BlockPos pos) {
        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -2, -1), pos.offset(1, -2, 1))) {
            if (!isRightGround(world, blockPos)) return false;
        }
        for (BlockPos blockPos1 : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, -1, 2))) {
            if (!isRightGround(world, blockPos1)) return false;
        }
        for (BlockPos blockPos2 : BlockPos.betweenClosed(pos.offset(3, -1, -1), pos.offset(3, -1, 1))) {
            if (!isRightGround(world, blockPos2)) return false;
        }
        for (BlockPos blockPos3 : BlockPos.betweenClosed(pos.offset(-3, -1, -1), pos.offset(-3, -1, 1))) {
            if (!isRightGround(world, blockPos3)) return false;
        }
        for (BlockPos blockPos4 : BlockPos.betweenClosed(pos.offset(-1, -1, 3), pos.offset(1, -1, 3))) {
            if (!isRightGround(world, blockPos4)) return false;
        }
        for (BlockPos blockPos5 : BlockPos.betweenClosed(pos.offset(-1, -1, -3), pos.offset(1, -1, -3))) {
            if (!isRightGround(world, blockPos5)) return false;
        }
        return true;
    }

    private void placePondAt(WorldGenLevel world, BlockPos pos, RandomSource rand, boolean flowers, BlockState flower) {
        for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, -1, 2))) {
            placeWaterAt(world, blockPos);
        }
        for (BlockPos blockPos1 : BlockPos.betweenClosed(pos.offset(3, -1, -1), pos.offset(3, -1, 1))) {
            placeWaterAt(world, blockPos1);
        }
        for (BlockPos blockPos2 : BlockPos.betweenClosed(pos.offset(-3, -1, -1), pos.offset(-3, -1, 1))) {
            placeWaterAt(world, blockPos2);
        }
        for (BlockPos blockPos3 : BlockPos.betweenClosed(pos.offset(-1, -1, 3), pos.offset(1, -1, 3))) {
            placeWaterAt(world, blockPos3);
        }
        for (BlockPos blockPos4 : BlockPos.betweenClosed(pos.offset(-1, -1, -3), pos.offset(1, -1, -3))) {
            placeWaterAt(world, blockPos4);
        }

        placeWaterAt(world, pos.offset(0, -2, 0));
        placeWaterAt(world, pos.offset(1, -2, 0));
        placeWaterAt(world, pos.offset(-1, -2, 0));
        placeWaterAt(world, pos.offset(0, -2, 1));
        placeWaterAt(world, pos.offset(0, -2, -1));

        placeWaterRandomlyAt(world, pos.offset(-1, -2, -1), rand);
        placeWaterRandomlyAt(world, pos.offset(-1, -2, 1), rand);
        placeWaterRandomlyAt(world, pos.offset(1, -2, -1), rand);
        placeWaterRandomlyAt(world, pos.offset(1, -2, 1), rand);

        for (BlockPos blockPos5 : BlockPos.betweenClosed(pos.offset(3, 0, 2), pos.offset(-3, 3, -2))) {
            placeAirAt(world, blockPos5);
        }
        for (BlockPos blockPos6 : BlockPos.betweenClosed(pos.offset(2, 0, 3), pos.offset(-2, 3, -3))) {
            placeAirAt(world, blockPos6);
        }
        for (BlockPos blockPos7 : BlockPos.betweenClosed(pos.offset(4, 0, 1), pos.offset(4, 3, -1))) {
            placeAirAt(world, blockPos7);
        }
        for (BlockPos blockPos8 : BlockPos.betweenClosed(pos.offset(-4, 0, 1), pos.offset(-4, 3, -1))) {
            placeAirAt(world, blockPos8);
        }
        for (BlockPos blockPos9 : BlockPos.betweenClosed(pos.offset(1, 0, 4), pos.offset(-1, 3, 4))) {
            placeAirAt(world, blockPos9);
        }
        for (BlockPos blockPos10 : BlockPos.betweenClosed(pos.offset(1, 0, -4), pos.offset(-1, 3, -4))) {
            placeAirAt(world, blockPos10);
        }

        placeLilyPadAt(world, pos.offset(2, 0, 1), rand);
        placeLilyPadAt(world, pos.offset(2, 0, -1), rand);
        placeLilyPadAt(world, pos.offset(-2, 0, 1), rand);
        placeLilyPadAt(world, pos.offset(-2, 0, -1), rand);
        placeLilyPadAt(world, pos.offset(1, 0, 2), rand);
        placeLilyPadAt(world, pos.offset(-1, 0, 2), rand);
        placeLilyPadAt(world, pos.offset(1, 0, -2), rand);
        placeLilyPadAt(world, pos.offset(-1, 0, -2), rand);

        if (flowers) {
            placeBambooOrFlowerAt(world, pos.offset(4, 0, 1), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(4, 0, -1), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-4, 0, 1), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-4, 0, -1), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(1, 0, 4), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-1, 0, 4), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(1, 0, -4), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-1, 0, -4), rand, flower);

            placeBambooOrFlowerAt(world, pos.offset(3, 0, 2), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(3, 0, -2), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-3, 0, 2), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-3, 0, -2), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(2, 0, 3), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-2, 0, 3), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(2, 0, -3), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-2, 0, -3), rand, flower);

            placeBambooOrFlowerAt(world, pos.offset(4, 0, 0), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(-4, 0, 0), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(0, 0, 4), rand, flower);
            placeBambooOrFlowerAt(world, pos.offset(0, 0, -4), rand, flower);
        } else {
            placeBambooAt(world, pos.offset(4, 0, 1), rand);
            placeBambooAt(world, pos.offset(4, 0, -1), rand);
            placeBambooAt(world, pos.offset(-4, 0, 1), rand);
            placeBambooAt(world, pos.offset(-4, 0, -1), rand);
            placeBambooAt(world, pos.offset(1, 0, 4), rand);
            placeBambooAt(world, pos.offset(-1, 0, 4), rand);
            placeBambooAt(world, pos.offset(1, 0, -4), rand);
            placeBambooAt(world, pos.offset(-1, 0, -4), rand);

            placeBambooAt(world, pos.offset(3, 0, 2), rand);
            placeBambooAt(world, pos.offset(3, 0, -2), rand);
            placeBambooAt(world, pos.offset(-3, 0, 2), rand);
            placeBambooAt(world, pos.offset(-3, 0, -2), rand);
            placeBambooAt(world, pos.offset(2, 0, 3), rand);
            placeBambooAt(world, pos.offset(-2, 0, 3), rand);
            placeBambooAt(world, pos.offset(2, 0, -3), rand);
            placeBambooAt(world, pos.offset(-2, 0, -3), rand);

            placeBambooAt(world, pos.offset(4, 0, 0), rand);
            placeBambooAt(world, pos.offset(-4, 0, 0), rand);
            placeBambooAt(world, pos.offset(0, 0, 4), rand);
            placeBambooAt(world, pos.offset(0, 0, -4), rand);
        }
    }

    private void placeBambooOrFlowerAt(WorldGenLevel world, BlockPos pos, RandomSource rand, BlockState flower) {
        this.placeGrassAt(world, pos.below());

        if (rand.nextInt(4) == 0 && world.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
            int randHeight = rand.nextInt(3) + 1;

            for (int height = 0; height <= randHeight; ++height) {
                if (world.isEmptyBlock(pos.above(height))) {
                    if ((randHeight < 3 && height == randHeight) || (randHeight == 3 && height == randHeight - 1)) {
                        setLogState(world, pos.above(height), BAMBOO_SMALL_LEAVES);
                    } else if (randHeight == 3 && height == randHeight) {
                        setLogState(world, pos.above(height), BAMBOO_LARGE_LEAVES);
                    } else {
                        setLogState(world, pos.above(height), BAMBOO_BASE);
                    }
                }
            }
        } else if (rand.nextInt(3) == 0 && world.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) && world.isEmptyBlock(pos)) {
            setLogState(world, pos, flower);
        }
    }

    private void placeBambooAt(WorldGenLevel world, BlockPos pos, RandomSource rand) {
        this.placeGrassAt(world, pos.below());

        if (rand.nextInt(4) == 0 && world.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
            int randHeight = rand.nextInt(3) + 1;

            for (int height = 0; height <= randHeight; ++height) {
                if (world.isEmptyBlock(pos.above(height))) {
                    if ((randHeight < 3 && height == randHeight) || (randHeight == 3 && height == randHeight - 1)) {
                        setLogState(world, pos.above(height), BAMBOO_SMALL_LEAVES);
                    } else if (randHeight == 3 && height == randHeight) {
                        setLogState(world, pos.above(height), BAMBOO_LARGE_LEAVES);
                    } else {
                        setLogState(world, pos.above(height), BAMBOO_BASE);
                    }
                }
            }
        }
    }

    private void placeDirtAt(WorldGenLevel world, BlockPos pos) {
        if (world.getBlockState(pos).isAir() || world.getBlockState(pos).is(Blocks.STONE) || world.getBlockState(pos).is(Blocks.CAVE_AIR)) {
            setLogState(world, pos, Blocks.DIRT.defaultBlockState());
        }
    }

    private void placeGrassAt(WorldGenLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.isAir() || state.is(Blocks.DIRT) || state.is(Blocks.STONE) || state.is(Blocks.CAVE_AIR)
                || state.is(HanamiBlocks.YAMAZAKURA_LEAF_CARPET.get())) {
            setLogState(world, pos, Blocks.GRASS_BLOCK.defaultBlockState());
        }
    }

    private void placeLilyPadAt(WorldGenLevel world, BlockPos pos, RandomSource rand) {
        if (rand.nextInt(3) == 0 && !world.getBlockState(pos).is(HanamiBlocks.YAMAZAKURA_LOG.get())) {
            this.setLogState(world, pos, Blocks.LILY_PAD.defaultBlockState());
        }
    }

    private void placeAirAt(WorldGenLevel world, BlockPos pos) {
        if (!world.getBlockState(pos).is(HanamiBlocks.YAMAZAKURA_LEAVES.get())
                && !world.getBlockState(pos).is(HanamiBlocks.YAMAZAKURA_LOG.get())) {
            this.setLogState(world, pos, Blocks.AIR.defaultBlockState());
        }
    }

    private void placeWaterRandomlyAt(WorldGenLevel world, BlockPos pos, RandomSource rand) {
        if (rand.nextBoolean()) {
            this.placeWaterAt(world, pos);
        }
    }

    private void placeWaterAt(WorldGenLevel world, BlockPos pos) {
        if (world.getBlockState(pos.above()).is(HanamiBlocks.YAMAZAKURA_LOG.get())) {
            this.setLogState(world, pos, HanamiBlocks.YAMAZAKURA_LOG.get().defaultBlockState());
        } else {
            this.setLogState(world, pos, Blocks.WATER.defaultBlockState());
        }
        this.placeDirtAt(world, pos.below());
    }

    private static boolean isRightGround(WorldGenLevel world, BlockPos pos) {
        return world.isStateAtPosition(pos, state -> state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.STONE));
    }

    private static void setLogState(WorldGenLevel world, BlockPos pos, BlockState state) {
        world.setBlock(pos, state, 18);
    }
}
