package com.teamaurora.fruitful.gametest;

import com.teamaurora.fruitful.common.block.OakBlossomBlock;
import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Deterministic checks for the moon-phase leaf transformations. Instead of waiting for real
 * random ticks (which depend on world tick scheduling and moon phase timing), each test places a
 * leaf, sets the relevant moon phase via day time, then calls {@code randomTick} directly.
 *
 * Moon brightness table (DimensionType.MOON_BRIGHTNESS_PER_PHASE):
 *   phase 0 (full moon) = 1.0, phase 4 (new moon) = 0.0. Day 0..23999 => phase 0.
 *
 * All blocks live inside a 3x3x3 air template, placed at relative pos (1,1,1).
 */
@GameTestHolder("bayou_blues")
@PrefixGameTestTemplate(false)
public class FruitfulGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    // Full moon (brightness == 1.0): flowering -> blossoming
    @GameTest(template = "empty")
    public void floweringToBlossomFullMoon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setFullMoon(level);
        level.setBlockAndUpdate(helper.absolutePos(POS),
                withDistance(FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState()));
        level.getBlockState(helper.absolutePos(POS)).randomTick(level, helper.absolutePos(POS), level.random);
        helper.assertBlockPresent(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // New moon (brightness <= 0.25): apple leaf -> budding leaf
    @GameTest(template = "empty")
    public void appleToBuddingNewMoon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        level.setBlockAndUpdate(helper.absolutePos(POS),
                withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        level.getBlockState(helper.absolutePos(POS)).randomTick(level, helper.absolutePos(POS), level.random);
        helper.assertBlockPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // The falling apple must land as particles only: no ItemEntity may be spawned by the entity
    // itself (W-11: one harvest, one apple; the single item comes from the leaf's popResource).
    @GameTest(template = "empty")
    public void fallingAppleDoesNotDoubleFruit(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        // Solid floor so the projectile hits the ground within the test.
        level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        helper.runAfterDelay(1, () -> {
            var apple = new com.teamaurora.fruitful.common.entity.FallingAppleEntity(level,
                    pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5);
            apple.setDeltaMovement(0, -0.5, 0);
            level.addFreshEntity(apple);
        });
        helper.runAfterDelay(60, () -> {
            var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(4.0),
                    e -> e.getItem().is(net.minecraft.world.item.Items.APPLE));
            helper.assertTrue(items.size() == 0,
                    "falling apple must not spawn items, got " + items.size());
            helper.succeed();
        });
    }

    // Brightness <= 0.75 and pollinated: blossoming -> apple leaf
    @GameTest(template = "empty")
    public void pollinatedBlossomToApple(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockState blossom = withDistance(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState())
                .setValue(OakBlossomBlock.POLLINATED, true);
        level.setBlockAndUpdate(helper.absolutePos(POS), blossom);
        level.getBlockState(helper.absolutePos(POS)).randomTick(level, helper.absolutePos(POS), level.random);
        helper.assertBlockPresent(FruitfulBlocks.APPLE_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Brightness <= 0.75 and NOT pollinated: blossoming -> budding leaf
    @GameTest(template = "empty")
    public void unpollinatedBlossomToBudding(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockState blossom = withDistance(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState())
                .setValue(OakBlossomBlock.POLLINATED, false);
        level.setBlockAndUpdate(helper.absolutePos(POS), blossom);
        level.getBlockState(helper.absolutePos(POS)).randomTick(level, helper.absolutePos(POS), level.random);
        helper.assertBlockPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Detached leaf (DISTANCE 7, PERSISTENT false) must not transform: decay path handles it.
    @GameTest(template = "empty")
    public void detachedLeafDoesNotTransform(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockState detached = FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 7)
                .setValue(LeavesBlock.PERSISTENT, false)
                .setValue(LeavesBlock.WATERLOGGED, false);
        level.setBlockAndUpdate(helper.absolutePos(POS), detached);
        level.getBlockState(helper.absolutePos(POS)).randomTick(level, helper.absolutePos(POS), level.random);
        // Vanilla decay removes the block in the same random tick; it must not transform either.
        helper.assertBlockNotPresent(FruitfulBlocks.APPLE_OAK_LEAVES.get(), POS);
        helper.assertBlockNotPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Fire values mirror the old FireBlock registrations (vanilla oak leaves / planks). The old
    // registerFlammable(block, encouragement, flammability) maps to spread/flammability here.
    @GameTest(template = "empty")
    public void fireValuesMatchVanilla(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);

        BlockState leaves = withDistance(FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState());
        helper.assertTrue(leaves.getFlammability(level, pos, Direction.UP) == 60, "leaves flammability");
        helper.assertTrue(leaves.getFireSpreadSpeed(level, pos, Direction.UP) == 30, "leaves spread");
        BlockState wet = leaves.setValue(LeavesBlock.WATERLOGGED, true);
        helper.assertTrue(wet.getFlammability(level, pos, Direction.UP) == 0, "waterlogged leaves flammability");
        helper.assertTrue(wet.getFireSpreadSpeed(level, pos, Direction.UP) == 0, "waterlogged leaves spread");

        BlockState hedge = FruitfulBlocks.BUDDING_OAK_HEDGE.get().defaultBlockState();
        helper.assertTrue(hedge.getFlammability(level, pos, Direction.UP) == 20, "hedge flammability");
        helper.assertTrue(hedge.getFireSpreadSpeed(level, pos, Direction.UP) == 5, "hedge spread");

        BlockState carpet = FruitfulBlocks.APPLE_OAK_LEAF_CARPET.get().defaultBlockState();
        helper.assertTrue(carpet.getFlammability(level, pos, Direction.UP) == 60, "carpet flammability");
        helper.assertTrue(carpet.getFireSpreadSpeed(level, pos, Direction.UP) == 30, "carpet spread");
        helper.succeed();
    }

    // 1.16.5 leaves had no WATERLOGGED property; 1.20.1 leaves do. Transformations must carry the water.
    @GameTest(template = "empty")
    public void waterloggedLeafKeepsWaterOnTransform(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setFullMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.FLOWERING_OAK_LEAVES.get().defaultBlockState())
                .setValue(LeavesBlock.WATERLOGGED, true));
        level.getBlockState(pos).randomTick(level, pos, level.random);
        helper.assertBlockPresent(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), POS);
        helper.assertBlockProperty(POS, LeavesBlock.WATERLOGGED, true);
        helper.succeed();
    }

    // A bee standing next to an un-pollinated blossoming leaf should pollinate it (BeeMixin on aiStep).
    // 1/15 per tick; over 200 ticks a miss is astronomically unlikely.
    @GameTest(template = "empty", timeoutTicks = 300)
    public void beePollinatesBlossomingLeaf(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Other tests change the global day time while this one waits; disable random ticking so the
        // blossoming leaf cannot transform behind our back (its randomTick acts when brightness <= 0.75).
        level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(0, level.getServer());
        BlockPos leafPos = new BlockPos(1, 1, 1);
        BlockState blossom = FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 1)
                .setValue(LeavesBlock.PERSISTENT, false)
                .setValue(LeavesBlock.WATERLOGGED, false)
                .setValue(OakBlossomBlock.POLLINATED, false);
        level.setBlockAndUpdate(helper.absolutePos(leafPos), blossom);
        // NoAI only stops goals; aiStep (the mixin injection point) still runs every tick.
        // NoGravity keeps the bee inside the 3x3x3 scan for the whole wait.
        Bee bee = helper.spawn(EntityType.BEE, new BlockPos(1, 2, 1));
        bee.setNoAi(true);
        bee.setNoGravity(true);
        // BeeMixin requires hasNectar() like 1.16.5's FindPollinationTargetGoal.canUse().
        CompoundTag tag = new CompoundTag();
        bee.saveWithoutId(tag);
        tag.putBoolean("HasNectar", true);
        bee.load(tag);

        helper.runAfterDelay(200, () -> {
            helper.assertBlockProperty(leafPos, OakBlossomBlock.POLLINATED, true);
            helper.succeed();
        });
    }

    // Regression: tree placement must never treat a leaf canopy as ground. This is exactly how the
    // "tree stacked on top of another tree with a dirt block under it" bug happened:
    //   Heightmap.OCEAN_FLOOR uses blocksMotion() -> isSolid() -> collision shape. LeavesBlock keeps
    //   a full-block collision shape, so OCEAN_FLOOR counts leaves as floor; without a would_survive
    //   filter the tree feature ran there and TrunkPlacer.setDirtAt replaced the leaf with dirt.
    // Test 1 pins the root cause: a leaf block rises the OCEAN_FLOOR heightmap.
    @GameTest(template = "empty")
    public void leavesCountAsOceanFloorHeight(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(POS);
        level.setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(base.above(), withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        int height = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR,
                base.getX(), base.getZ());
        helper.assertTrue(height > base.getY() + 1,
                "OCEAN_FLOOR should count leaves as floor (got " + height + " for base y " + base.getY() + ")");
        helper.succeed();
    }

    // Test 2 pins the fix: the would_survive(flowering_oak_sapling) predicate rejects a leaf canopy,
    // so the placement filter installed in flowering_oak_infrequent / forest_flower_trees blocks it.
    @GameTest(template = "empty")
    public void saplingWouldNotSurviveOnLeaves(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos base = helper.absolutePos(POS);
        level.setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
        BlockPos above = base.above();
        level.setBlockAndUpdate(above, withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));

        BlockState sapling = FruitfulBlocks.FLOWERING_OAK_SAPLING.get().defaultBlockState();
        helper.assertFalse(sapling.canSurvive(level, above.above()),
                "flowering oak sapling must not survive on top of leaves");
        level.setBlockAndUpdate(above, Blocks.DIRT.defaultBlockState());
        helper.assertTrue(sapling.canSurvive(level, above.above()),
                "flowering oak sapling must survive on dirt");
        helper.succeed();
    }

    private static BlockState withDistance(BlockState state) {
        return state.setValue(LeavesBlock.DISTANCE, 1)
                .setValue(LeavesBlock.PERSISTENT, false)
                .setValue(LeavesBlock.WATERLOGGED, false);
    }

    // Light fallback: at quarter moon (phase 5 => 0.75, daylight) a budding leaf must eventually
    // become flowering through repeated random ticks, proving the light branch runs at all.
    // The light path is probabilistic (1/26..1/51 per tick), so loop until it fires.
    @GameTest(template = "empty", timeoutTicks = 100)
    public void lightGrowsBuddingToFlowering(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setQuarterMoonDaylight(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.BUDDING_OAK_LEAVES.get().defaultBlockState()));
        for (int i = 0; i < 2000; i++) {
            if (!(level.getBlockState(pos).getBlock() == FruitfulBlocks.BUDDING_OAK_LEAVES.get())) {
                break;
            }
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
        helper.assertBlockPresent(FruitfulBlocks.FLOWERING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Day phase 5 with brightness 0.75 and, being day time, enough skylight for the light branch.
    private static void setQuarterMoonDaylight(ServerLevel level) {
        level.setDayTime(5 * 24000L);
    }

    // Full moon must skip the light branch entirely: a budding leaf with no blossoming neighbour
    // goes straight to blossoming through the moon ritual, not via a probabilistic light step.
    @GameTest(template = "empty")
    public void lightDoesNotRunAtFullMoon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setFullMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.BUDDING_OAK_LEAVES.get().defaultBlockState()));
        level.getBlockState(pos).randomTick(level, pos, level.random);
        helper.assertBlockPresent(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), POS);
        helper.assertBlockProperty(POS, OakBlossomBlock.POLLINATED, false);
        helper.succeed();
    }

    // Half moon (phase 6 => 0.5, daylight): an unpollinated blossoming leaf must stay blossoming
    // (light window), not reset to budding, and NOT jump straight to apple in one tick.
    @GameTest(template = "empty")
    public void unpollinatedBlossomStaysAtHalfMoon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setHalfMoonDaylight(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get().defaultBlockState())
                .setValue(OakBlossomBlock.POLLINATED, false));
        // ONE random tick: the reset threshold is 0.25, so this tick must leave it blossoming.
        level.getBlockState(pos).randomTick(level, pos, level.random);
        helper.assertBlockPresent(FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    private static void setHalfMoonDaylight(ServerLevel level) {
        level.setDayTime(6 * 24000L);
    }

    // Persistent leaves never grow: budding -> nothing, even after many random ticks.
    @GameTest(template = "empty")
    public void persistentLeafNeverGrows(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setQuarterMoonDaylight(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, FruitfulBlocks.BUDDING_OAK_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 1)
                .setValue(LeavesBlock.PERSISTENT, true)
                .setValue(LeavesBlock.WATERLOGGED, false));
        for (int i = 0; i < 500; i++) {
            level.getBlockState(pos).randomTick(level, pos, level.random);
        }
        helper.assertBlockPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Shears pick: apple -> flowering leaf, shears take 1 damage.
    @GameTest(template = "empty")
    public void shearsPickReturnsFlowering(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        var player = helper.makeMockPlayer();
        net.minecraft.world.item.ItemStack shears = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHEARS);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, shears);
        helper.useBlock(POS, player,
                new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), net.minecraft.core.Direction.UP, pos, false));
        helper.assertBlockPresent(FruitfulBlocks.FLOWERING_OAK_LEAVES.get(), POS);
        helper.assertTrue(shears.getDamageValue() == 1, "shears should lose 1 durability, got " + shears.getDamageValue());
        helper.succeed();
    }

    // Empty-hand pick: apple -> budding leaf.
    @GameTest(template = "empty")
    public void emptyHandPickReturnsBudding(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        var player = helper.makeMockPlayer();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        helper.useBlock(POS, player,
                new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), net.minecraft.core.Direction.UP, pos, false));
        helper.assertBlockPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Non-empty, non-shears item must pass through: the block stays apple and can be placed onto.
    @GameTest(template = "empty")
    public void otherItemPassesInteraction(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setNewMoon(level);
        BlockPos pos = helper.absolutePos(POS);
        level.setBlockAndUpdate(pos, withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        var player = helper.makeMockPlayer();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
        helper.useBlock(POS, player,
                new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), net.minecraft.core.Direction.UP, pos, false));
        helper.assertBlockPresent(FruitfulBlocks.APPLE_OAK_LEAVES.get(), POS);
        helper.succeed();
    }

    // Full moon infection: natural vanilla oak next to apple leaves must eventually become budding.
    // 1/9 x 1/9 per tick per direction; loop until it fires (a miss over 5000 ticks is ~0).
    @GameTest(template = "empty", timeoutTicks = 100)
    public void appleLeavesInfectNaturalOak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setFullMoon(level);
        BlockPos applePos = helper.absolutePos(POS);
        BlockPos oakPos = applePos.east();
        level.setBlockAndUpdate(applePos,
                withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        level.setBlockAndUpdate(oakPos, Blocks.OAK_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 2)
                .setValue(LeavesBlock.PERSISTENT, false)
                .setValue(LeavesBlock.WATERLOGGED, false));
        for (int i = 0; i < 5000; i++) {
            if (level.getBlockState(oakPos).getBlock() == FruitfulBlocks.BUDDING_OAK_LEAVES.get()) {
                break;
            }
            // Re-pin the apple leaf: at full moon it would itself blossom via the moon branch.
            level.setBlockAndUpdate(applePos,
                    withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
            level.getBlockState(applePos).randomTick(level, applePos, level.random);
        }
        helper.assertBlockPresent(FruitfulBlocks.BUDDING_OAK_LEAVES.get(),
                new BlockPos(2, 1, 1));
        // The converted leaf must copy the target's own distance (2), not the apple leaf's.
        helper.assertBlockProperty(new BlockPos(2, 1, 1), LeavesBlock.DISTANCE, 2);
        helper.succeed();
    }

    // Persistent vanilla oak must never be infected (player-placed decoration stays vanilla).
    @GameTest(template = "empty", timeoutTicks = 100)
    public void infectionSkipsPersistentOak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setFullMoon(level);
        BlockPos applePos = helper.absolutePos(POS);
        BlockPos oakPos = applePos.east();
        level.setBlockAndUpdate(applePos,
                withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
        level.setBlockAndUpdate(oakPos, Blocks.OAK_LEAVES.defaultBlockState()
                .setValue(LeavesBlock.DISTANCE, 2)
                .setValue(LeavesBlock.PERSISTENT, true)
                .setValue(LeavesBlock.WATERLOGGED, false));
        for (int i = 0; i < 5000; i++) {
            level.setBlockAndUpdate(applePos,
                    withDistance(FruitfulBlocks.APPLE_OAK_LEAVES.get().defaultBlockState()));
            level.getBlockState(applePos).randomTick(level, applePos, level.random);
        }
        helper.assertBlockPresent(Blocks.OAK_LEAVES, new BlockPos(2, 1, 1));
        helper.assertBlockProperty(new BlockPos(2, 1, 1), LeavesBlock.PERSISTENT, true);
        helper.succeed();
    }

    // Day 0..23999 is moon phase 0 => brightness 1.0 (full moon).
    private static void setFullMoon(ServerLevel level) {
        level.setDayTime(0L);
    }

    // Moon phase 4 => brightness 0.0 (new moon); day 4*24000 = 96000.
    private static void setNewMoon(ServerLevel level) {
        level.setDayTime(96000L);
    }
}
