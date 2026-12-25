package com.teamaurora.bayou_blues.mixin;

import com.teamaurora.fruitful.common.block.OakBlossomBlock;
import com.teamaurora.fruitful.core.registry.FruitfulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reproduces the original mod's "bee pollinates blossoming leaves" behaviour. The old
 * FindPollinationTargetGoal no longer exists; we hook {@code Bee.aiStep} (runs every tick,
 * {@code this} is the Bee), matching the original's per-tick 1-in-15 3x3x3 scan. In 1.16.5
 * the goal's canUse() gated pollination on hasNectar() and a crop counter below 10; since
 * aiStep runs unconditionally, reapply those gates here. Any un-pollinated blossoming leaf
 * is marked pollinated and the bee's crop counter is incremented like vanilla.
 */
@Mixin(Bee.class)
public abstract class BeeMixin {

    @Shadow
    private int numCropsGrownSincePollination;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void fruitful$pollinateBlossomingLeaves(CallbackInfo ci) {
        Bee bee = (Bee) (Object) this;
        if (bee.level().isClientSide || !bee.hasNectar() || this.numCropsGrownSincePollination >= 10) {
            return;
        }
        if (bee.getRandom().nextInt(15) != 0) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    // Skip the eight far corners, matching the original 3x3x3 minus corners scan.
                    if (Math.abs(x) == 1 && Math.abs(y) == 1 && Math.abs(z) == 1) {
                        continue;
                    }
                    cursor.setWithOffset(bee.blockPosition(), x, y, z);
                    BlockState state = bee.level().getBlockState(cursor);
                    Block block = state.getBlock();
                    if (block == FruitfulBlocks.BLOSSOMING_OAK_LEAVES.get()
                            && !state.getValue(LeavesBlock.PERSISTENT)
                            && !state.getValue(OakBlossomBlock.POLLINATED)) {
                        bee.level().levelEvent(2005, cursor, 0);
                        bee.level().setBlock(cursor, state.setValue(OakBlossomBlock.POLLINATED, true), 3);
                        bee.incrementNumCropsGrownSincePollination();
                    }
                }
            }
        }
    }
}
