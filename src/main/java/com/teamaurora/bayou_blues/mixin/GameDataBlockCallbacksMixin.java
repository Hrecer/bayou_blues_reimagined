package com.teamaurora.bayou_blues.mixin;

import com.teamaurora.enhanced_mushrooms.common.block.MushroomStemBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.IForgeRegistryInternal;
import net.minecraftforge.registries.RegistryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 原 Enhanced Mushrooms 的 mixin（仅包名按 D6 变更，注入方法名保留来源前缀）。
// Forge 的 BlockCallbacks.onAdd 只做一件事：替换 minecraft: 命名空间的方块时校验
// state 序列（数量/顺序）不变，否则抛异常（仅 oldBlock != null 的真实替换触发）。
// 本模组用自有 MushroomStemBlock 顶替 minecraft:mushroom_stem，仅放行这一次替换。
@Mixin(targets = "net.minecraftforge.registries.GameData$BlockCallbacks")
public class GameDataBlockCallbacksMixin {
    @Inject(
            method = "onAdd(Lnet/minecraftforge/registries/IForgeRegistryInternal;Lnet/minecraftforge/registries/RegistryManager;ILnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/block/Block;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void enhanced_mushrooms$allowMushroomStemReplacement(IForgeRegistryInternal<Block> owner, RegistryManager stage, int id, ResourceKey<Block> key, Block block, Block oldBlock, CallbackInfo ci) {
        if (oldBlock != null && block.getClass() == MushroomStemBlock.class
                    && key.location().equals(ResourceLocation.fromNamespaceAndPath("minecraft", "mushroom_stem"))) {
            ci.cancel();
        }
    }
}
