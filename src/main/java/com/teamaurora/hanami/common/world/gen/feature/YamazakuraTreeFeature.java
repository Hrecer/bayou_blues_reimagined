package com.teamaurora.hanami.common.world.gen.feature;

import com.mojang.serialization.Codec;
import com.teamaurora.hanami.core.registry.HanamiBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraftforge.common.IPlantable;

/**
 * 山樱树（照 1.16 {@code YamazakuraTreeFeature} 逐行重写，方案 §5.1）。
 *
 * <p>树高 4/5/6；四向分支各 1/2；顶端 25% 满冠 / 75% 薄冠；随机叶 65%。
 * 只读 {@code trunkProvider} 与 {@code foliageProvider}，其余 {@link TreeConfiguration}
 * 必填字段是合法占位（§3.7）。
 */
public class YamazakuraTreeFeature extends Feature<TreeConfiguration> {

    public YamazakuraTreeFeature(Codec<TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<TreeConfiguration> context) {
        WorldGenLevel world = context.level();
        RandomSource rand = context.random();
        BlockPos position = context.origin();
        TreeConfiguration config = context.config();

        int logHeight = rand.nextInt(3) + 4;
        int branchEast1 = -1;
        int branchEast2 = -1;
        int branchWest1 = -1;
        int branchWest2 = -1;
        int branchNorth1 = -1;
        int branchNorth2 = -1;
        int branchSouth1 = -1;
        int branchSouth2 = -1;
        int randChooser;

        int branchChance = 2; // one in n

        if (logHeight == 4) {
            if (rand.nextInt(branchChance) == 0) branchEast1 = 3;
            if (rand.nextInt(branchChance) == 0) branchWest1 = 3;
            if (rand.nextInt(branchChance) == 0) branchNorth1 = 3;
            if (rand.nextInt(branchChance) == 0) branchSouth1 = 3;
        } else if (logHeight == 5) {
            if (rand.nextInt(branchChance) == 0) branchEast1 = 3 + rand.nextInt(2);
            if (rand.nextInt(branchChance) == 0) branchWest1 = 3 + rand.nextInt(2);
            if (rand.nextInt(branchChance) == 0) branchNorth1 = 3 + rand.nextInt(2);
            if (rand.nextInt(branchChance) == 0) branchSouth1 = 3 + rand.nextInt(2);
        } else if (logHeight == 6) {
            if (rand.nextInt(branchChance) == 0) {
                randChooser = rand.nextInt(4);
                if (randChooser == 3) {
                    branchEast1 = 3;
                    branchEast2 = 5;
                } else {
                    branchEast1 = 3 + randChooser;
                }
            }
            if (rand.nextInt(branchChance) == 0) {
                randChooser = rand.nextInt(4);
                if (randChooser == 3) {
                    branchWest1 = 3;
                    branchWest2 = 5;
                } else {
                    branchWest1 = 3 + randChooser;
                }
            }
            if (rand.nextInt(branchChance) == 0) {
                randChooser = rand.nextInt(4);
                if (randChooser == 3) {
                    branchNorth1 = 3;
                    branchNorth2 = 5;
                } else {
                    branchNorth1 = 3 + randChooser;
                }
            }
            if (rand.nextInt(branchChance) == 0) {
                randChooser = rand.nextInt(4);
                if (randChooser == 3) {
                    branchSouth1 = 3;
                    branchSouth2 = 5;
                } else {
                    branchSouth1 = 3 + randChooser;
                }
            }
        }
        Vec3i[] leafOffsets = new Vec3i[4];
        leafOffsets[0] = new Vec3i(0, 0, rand.nextInt(3) - 1);
        leafOffsets[1] = new Vec3i(0, 0, rand.nextInt(3) - 1);
        leafOffsets[2] = new Vec3i(rand.nextInt(3) - 1, 0, 0);
        leafOffsets[3] = new Vec3i(rand.nextInt(3) - 1, 0, 0);

        boolean flag = true;
        if (position.getY() >= world.getMinBuildHeight() + 1 && position.getY() + logHeight + 2 <= world.getMaxBuildHeight()) {
            for (int i = position.getY(); i <= position.getY() + logHeight + 2; ++i) {
                int j = 2;
                if (i <= position.getY() + logHeight - 2) {
                    j = 0;
                }
                if (i == position.getY() + logHeight + 2) {
                    j = 1;
                }

                BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

                BlockPos posOffset = position.offset(leafOffsets[0]);
                if (i - position.getY() == branchEast1 || i - position.getY() == branchEast2) {
                    if (!isAirOrLeaves(world, mutable.set(position.getX() + 1, i, position.getZ()))
                            || !isAirOrLeaves(world, mutable.set(position.getX() + 2, i, position.getZ()))
                            || !checkBranchLeaves(position.getX() + 2, i, posOffset.getZ(), world, mutable)) {
                        flag = false;
                    }
                }
                posOffset = position.offset(leafOffsets[1]);
                if (i - position.getY() == branchWest1 || i - position.getY() == branchWest2) {
                    if (!isAirOrLeaves(world, mutable.set(position.getX() - 1, i, position.getZ()))
                            || !isAirOrLeaves(world, mutable.set(position.getX() - 2, i, position.getZ()))
                            || !checkBranchLeaves(position.getX() - 2, i, posOffset.getZ(), world, mutable)) {
                        flag = false;
                    }
                }
                posOffset = position.offset(leafOffsets[2]);
                if (i - position.getY() == branchSouth1 || i - position.getY() == branchSouth2) {
                    if (!isAirOrLeaves(world, mutable.set(position.getX(), i, position.getZ() + 1))
                            || !isAirOrLeaves(world, mutable.set(position.getX(), i, position.getZ() + 2))
                            || !checkBranchLeaves(posOffset.getX(), i, position.getZ() + 2, world, mutable)) {
                        flag = false;
                    }
                }
                posOffset = position.offset(leafOffsets[3]);
                if (i - position.getY() == branchNorth1 || i - position.getY() == branchNorth2) {
                    if (!isAirOrLeaves(world, mutable.set(position.getX(), i, position.getZ() - 1))
                            || !isAirOrLeaves(world, mutable.set(position.getX(), i, position.getZ() - 2))
                            || !checkBranchLeaves(posOffset.getX(), i, position.getZ() - 2, world, mutable)) {
                        flag = false;
                    }
                }

                for (int k = position.getX() - j; k <= position.getX() + j && flag; ++k) {
                    for (int l = position.getZ() - j; l <= position.getZ() + j && flag; ++l) {
                        if (i >= world.getMinBuildHeight() && i < world.getMaxBuildHeight()) {
                            if (!isAirOrLeaves(world, mutable.set(k, i, l))) {
                                flag = false;
                            }
                        } else {
                            flag = false;
                        }
                    }
                }
            }
            if (!flag) {
                return false;
            } else if (isValidGround(world, position.below()) && position.getY() < world.getMaxBuildHeight() - logHeight - 2) {
                setDirtAt(world, position.below());

                for (int i2 = 0; i2 <= logHeight; ++i2) {
                    BlockPos blockpos = position.above(i2);
                    if (isAirOrLeaves(world, blockpos)) {
                        this.placeLogAt(world, blockpos, rand, config);
                    }
                    if (i2 == branchEast1 || i2 == branchEast2) {
                        if (isAirOrLeaves(world, blockpos.east())) {
                            this.placeLogXAt(world, blockpos.east(), rand, config);
                        }
                        if (rand.nextInt(4) > 0 || i2 == branchEast2) {
                            if (isAirOrLeaves(world, blockpos.east(2))) {
                                this.placeLogXAt(world, blockpos.east(2), rand, config);
                            }
                            if (rand.nextInt(4) == 0) {
                                this.placeLeavesAt(world, blockpos.east(2).offset(leafOffsets[0]), rand, config);
                            } else {
                                this.placeThinLeavesAt(world, blockpos.east(2).offset(leafOffsets[0]), rand, config);
                            }
                            this.placeSafeLeafAt(world, blockpos.east(3), rand, config);
                        } else {
                            this.placeSafeLeafAt(world, blockpos.east(2), rand, config);
                        }
                    }
                    if (i2 == branchWest1 || i2 == branchWest2) {
                        if (isAirOrLeaves(world, blockpos.west())) {
                            this.placeLogXAt(world, blockpos.west(), rand, config);
                        }
                        if (rand.nextInt(4) > 0 || i2 == branchWest2) {
                            if (isAirOrLeaves(world, blockpos.west(2))) {
                                this.placeLogXAt(world, blockpos.west(2), rand, config);
                            }
                            if (rand.nextInt(4) == 0) {
                                this.placeLeavesAt(world, blockpos.west(2).offset(leafOffsets[1]), rand, config);
                            } else {
                                this.placeThinLeavesAt(world, blockpos.west(2).offset(leafOffsets[1]), rand, config);
                            }
                            this.placeSafeLeafAt(world, blockpos.west(3), rand, config);
                        } else {
                            this.placeSafeLeafAt(world, blockpos.west(2), rand, config);
                        }
                    }
                    if (i2 == branchSouth1 || i2 == branchSouth2) {
                        if (isAirOrLeaves(world, blockpos.south())) {
                            this.placeLogZAt(world, blockpos.south(), rand, config);
                        }
                        if (rand.nextInt(4) > 0 || i2 == branchSouth2) {
                            if (isAirOrLeaves(world, blockpos.south(2))) {
                                this.placeLogZAt(world, blockpos.south(2), rand, config);
                            }
                            if (rand.nextInt(4) == 0) {
                                this.placeLeavesAt(world, blockpos.south(2).offset(leafOffsets[2]), rand, config);
                            } else {
                                this.placeThinLeavesAt(world, blockpos.south(2).offset(leafOffsets[2]), rand, config);
                            }
                            this.placeSafeLeafAt(world, blockpos.south(3), rand, config);
                        } else {
                            this.placeSafeLeafAt(world, blockpos.south(2), rand, config);
                        }
                    }
                    if (i2 == branchNorth1 || i2 == branchNorth2) {
                        if (isAirOrLeaves(world, blockpos.north())) {
                            this.placeLogZAt(world, blockpos.north(), rand, config);
                        }
                        if (rand.nextInt(4) > 0 || i2 == branchNorth2) {
                            if (isAirOrLeaves(world, blockpos.north(2))) {
                                this.placeLogZAt(world, blockpos.north(2), rand, config);
                            }
                            if (rand.nextInt(4) == 0) {
                                this.placeLeavesAt(world, blockpos.north(2).offset(leafOffsets[3]), rand, config);
                            } else {
                                this.placeThinLeavesAt(world, blockpos.north(2).offset(leafOffsets[3]), rand, config);
                            }
                            this.placeSafeLeafAt(world, blockpos.north(3), rand, config);
                        } else {
                            this.placeSafeLeafAt(world, blockpos.north(2), rand, config);
                        }
                    }
                    if (i2 == logHeight) {
                        this.placeLeavesAt(world, blockpos, rand, config);
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean checkBranchLeaves(int x, int y, int z, WorldGenLevel world, BlockPos.MutableBlockPos blockPos) {
        boolean flag = true;
        for (int i = y - 1; i <= y + 2; ++i) {
            int j = 2;
            if (i == y + 2) {
                j = 1;
            }

            for (int k = x - j; k <= x + j && flag; ++k) {
                for (int l = z - j; l <= z + j && flag; ++l) {
                    if (i >= world.getMinBuildHeight() && i < world.getMaxBuildHeight()) {
                        if (!isAirOrLeaves(world, blockPos.set(k, i, l))) {
                            flag = false;
                        }
                    } else {
                        flag = false;
                    }
                }
            }
        }
        return flag;
    }

    private void placeLogAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        setLogState(world, pos, config.trunkProvider.getState(rand, pos));
    }

    private void placeLogXAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        setLogState(world, pos, config.trunkProvider.getState(rand, pos).setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
    }

    private void placeLogZAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        setLogState(world, pos, config.trunkProvider.getState(rand, pos).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
    }

    private void placeLeavesAt(WorldGenLevel world, BlockPos source, RandomSource rand, TreeConfiguration config) {
        this.placeSafeLeafAt(world, source.offset(0, -2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, -1, 0), rand, config);

        for (BlockPos blockpos : BlockPos.betweenClosed(source.offset(-1, 0, -1), source.offset(1, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos, rand, config);
        }
        this.placeSafeLeafAt(world, source.offset(-1, -1, -1), rand, config);
        this.placeSafeLeafAt(world, source.offset(-1, -1, 1), rand, config);
        this.placeSafeLeafAt(world, source.offset(1, -1, -1), rand, config);
        this.placeSafeLeafAt(world, source.offset(1, -1, 1), rand, config);

        for (BlockPos blockpos1 : BlockPos.betweenClosed(source.offset(-2, 0, -1), source.offset(-2, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos1, rand, config);
        }
        for (BlockPos blockpos2 : BlockPos.betweenClosed(source.offset(-1, 0, -2), source.offset(1, 1, -2))) {
            this.placeSafeLeafAt(world, blockpos2, rand, config);
        }
        for (BlockPos blockpos3 : BlockPos.betweenClosed(source.offset(2, 0, -1), source.offset(2, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos3, rand, config);
        }
        for (BlockPos blockpos4 : BlockPos.betweenClosed(source.offset(-1, 0, 2), source.offset(1, 1, 2))) {
            this.placeSafeLeafAt(world, blockpos4, rand, config);
        }

        this.placeSafeLeafAt(world, source.offset(-2, -1, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(2, -1, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, -1, -2), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, -1, 2), rand, config);

        this.placeSafeLeafAt(world, source.offset(0, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(-1, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(1, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 2, -1), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 2, 1), rand, config);

        this.placeRandomLeafAt(world, source.offset(-2, -2, 0), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, -2, 0), rand, config);
        this.placeRandomLeafAt(world, source.offset(0, -2, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(0, -2, 2), rand, config);

        this.placeRandomLeafAt(world, source.offset(-2, -1, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-2, -1, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, -1, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, -1, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, -1, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, -1, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, -1, 2), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, -1, 2), rand, config);

        this.placeRandomLeafAt(world, source.offset(-1, 2, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, 2, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 2, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 2, 1), rand, config);
    }

    private void placeThinLeavesAt(WorldGenLevel world, BlockPos source, RandomSource rand, TreeConfiguration config) {
        this.placeSafeLeafAt(world, source.offset(0, -1, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 0, 0), rand, config);

        for (BlockPos blockpos : BlockPos.betweenClosed(source.offset(-1, 1, -1), source.offset(1, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos, rand, config);
        }
        this.placeSafeLeafAt(world, source.offset(-1, 0, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(1, 0, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 0, -1), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 0, 1), rand, config);

        for (BlockPos blockpos1 : BlockPos.betweenClosed(source.offset(-2, 1, -1), source.offset(-2, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos1, rand, config);
        }
        for (BlockPos blockpos2 : BlockPos.betweenClosed(source.offset(-1, 1, -2), source.offset(1, 1, -2))) {
            this.placeSafeLeafAt(world, blockpos2, rand, config);
        }
        for (BlockPos blockpos3 : BlockPos.betweenClosed(source.offset(2, 1, -1), source.offset(2, 1, 1))) {
            this.placeSafeLeafAt(world, blockpos3, rand, config);
        }
        for (BlockPos blockpos4 : BlockPos.betweenClosed(source.offset(-1, 1, 2), source.offset(1, 1, 2))) {
            this.placeSafeLeafAt(world, blockpos4, rand, config);
        }

        this.placeSafeLeafAt(world, source.offset(-2, 0, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(2, 0, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 0, -2), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 0, 2), rand, config);

        this.placeSafeLeafAt(world, source.offset(0, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(-1, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(1, 2, 0), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 2, -1), rand, config);
        this.placeSafeLeafAt(world, source.offset(0, 2, 1), rand, config);

        this.placeRandomLeafAt(world, source.offset(-2, -1, 0), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, -1, 0), rand, config);
        this.placeRandomLeafAt(world, source.offset(0, -1, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(0, -1, 2), rand, config);

        this.placeRandomLeafAt(world, source.offset(-2, 0, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-2, 0, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, 0, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(2, 0, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, 0, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 0, -2), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, 0, 2), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 0, 2), rand, config);

        this.placeRandomLeafAt(world, source.offset(-1, 2, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(-1, 2, 1), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 2, -1), rand, config);
        this.placeRandomLeafAt(world, source.offset(1, 2, 1), rand, config);
    }

    private void placeRandomLeafAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        if (rand.nextInt(20) < 13) {
            placeSafeLeafAt(world, pos, rand, config);
        }
    }

    private void placeSafeLeafAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        if (isAirOrLeaves(world, pos)) {
            placeLeafAt(world, pos, rand, config);
        }
    }

    private void placeLeafAt(WorldGenLevel world, BlockPos pos, RandomSource rand, TreeConfiguration config) {
        if (isAirOrLeaves(world, pos)) {
            setLogState(world, pos, config.foliageProvider.getState(rand, pos).setValue(LeavesBlock.DISTANCE, 1));
        }
    }

    private static void setLogState(WorldGenLevel world, BlockPos pos, BlockState state) {
        world.setBlock(pos, state, 18);
    }

    static boolean isAirOrLeaves(WorldGenLevel world, BlockPos pos) {
        return world.isStateAtPosition(pos, state -> state.isAir() || state.is(BlockTags.LEAVES));
    }

    static void setDirtAt(WorldGenLevel world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        if (block == Blocks.GRASS_BLOCK || block == Blocks.FARMLAND) {
            world.setBlock(pos, Blocks.DIRT.defaultBlockState(), 18);
        }
    }

    static boolean isValidGround(WorldGenLevel world, BlockPos pos) {
        return world.getBlockState(pos).canSustainPlant(world, pos, Direction.UP,
                (IPlantable) HanamiBlocks.YAMAZAKURA_SAPLING.get());
    }
}
