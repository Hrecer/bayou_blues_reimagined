package com.teamaurora.bayou_blues.mixin;

import com.teamaurora.enhanced_mushrooms.common.block.GlowshroomStemBlock;
import com.teamaurora.enhanced_mushrooms.core.EnhancedMushrooms;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.world.block.HugeGlowShroomBlock;

@Mixin(HugeGlowShroomBlock.class)
public class HugeGlowShroomBlockMixin {
    private static final ThreadLocal<BlockPos> enhanced_mushrooms$lastLowerStem = new ThreadLocal<>();

    @Redirect(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;copy(Lnet/minecraft/world/level/block/state/BlockBehaviour;)Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;")
    )
    private static BlockBehaviour.Properties enhanced_mushrooms$stemProperties(BlockBehaviour original) {
        if (GlowshroomStemBlock.isConstructing()) {
            return BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava();
        }
        return BlockBehaviour.Properties.copy(original);
    }

    @Redirect(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;randomTicks()Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;")
    )
    private static BlockBehaviour.Properties enhanced_mushrooms$skipRandomTicks(BlockBehaviour.Properties properties) {
        return GlowshroomStemBlock.isConstructing() ? properties : properties.randomTicks();
    }

    @Redirect(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;noOcclusion()Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;")
    )
    private static BlockBehaviour.Properties enhanced_mushrooms$skipNoOcclusion(BlockBehaviour.Properties properties) {
        return GlowshroomStemBlock.isConstructing() ? properties : properties.noOcclusion();
    }

    @Inject(method = "place", at = @At("HEAD"), remap = false)
    private static void enhanced_mushrooms$resetOffsetTracking(LevelAccessor level, RandomSource random, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        enhanced_mushrooms$lastLowerStem.remove();
    }

    @Redirect(
            method = "place",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 0, remap = true),
            remap = false
    )
    private static boolean enhanced_mushrooms$trackLowerStem(LevelAccessor level, BlockPos pos, BlockState state, int flags) {
        if (state.getBlock() instanceof GlowshroomStemBlock) {
            enhanced_mushrooms$lastLowerStem.set(pos);
        }
        return level.setBlock(pos, state, flags);
    }

    @Redirect(
            method = "place",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 1, remap = true),
            remap = false
    )
    private static boolean enhanced_mushrooms$replaceOffsetContact(LevelAccessor level, BlockPos pos, BlockState state, int flags) {
        BlockPos lower = enhanced_mushrooms$lastLowerStem.get();
        enhanced_mushrooms$lastLowerStem.remove();
        if (lower != null) {
            BlockState hyphae = enhanced_mushrooms$hyphaeState();
            if (hyphae != null && state.getBlock() instanceof GlowshroomStemBlock) {
                level.setBlock(lower, hyphae, flags);
                return level.setBlock(pos, hyphae, flags);
            }
        }
        return level.setBlock(pos, state, flags);
    }

    private static BlockState enhanced_mushrooms$hyphaeState() {
        Block hyphae = ForgeRegistries.BLOCKS.getValue(ResourceLocation.fromNamespaceAndPath(EnhancedMushrooms.MOD_ID, "glow_shroom_hyphae"));
        return hyphae == null ? null : hyphae.defaultBlockState();
    }
}
