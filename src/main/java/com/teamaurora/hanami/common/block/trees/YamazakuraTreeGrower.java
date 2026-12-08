package com.teamaurora.hanami.common.block.trees;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

/**
 * 山樱树苗生长：dense 判定 = 下方是灰化土（照 1.16 {@code YamazakuraTree.growTree}）。
 *
 * <p>1.20.1 {@link AbstractTreeGrower#growTree} 默认用"周围有花"当 dense，语义相反，
 * 必须覆写（方案 §5.6）。两份 configured_feature 在 H7 生成：
 * {@code hanami:yamazakura_tree}（普通 70:1）与 {@code hanami:yamazakura_tree_dense}（8:2）。
 */
public class YamazakuraTreeGrower extends AbstractTreeGrower {

    public static final ResourceKey<ConfiguredFeature<?, ?>> NORMAL =
            ResourceKey.create(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("bayou_blues", "yamazakura_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> DENSE =
            ResourceKey.create(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("bayou_blues", "yamazakura_tree_dense"));

    @Nullable
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource rand, boolean hasFlowers) {
        return NORMAL;
    }

    @Override
    public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource rand) {
        boolean dense = level.getBlockState(pos.below()).is(Blocks.PODZOL);
        ResourceKey<ConfiguredFeature<?, ?>> key = dense ? DENSE : NORMAL;

        var holder = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE)
                .getHolder(key).orElse(null);
        if (holder == null) {
            return false;
        }
        ConfiguredFeature<?, ?> feature = holder.value();
        BlockState fluidState = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, fluidState, 4);
        if (feature.place(level, generator, rand, pos)) {
            if (level.getBlockState(pos) == fluidState) {
                level.sendBlockUpdated(pos, state, fluidState, 2);
            }
            return true;
        }
        level.setBlock(pos, state, 4);
        return false;
    }
}
