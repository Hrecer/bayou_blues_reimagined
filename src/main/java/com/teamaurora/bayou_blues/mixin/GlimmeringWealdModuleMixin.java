package com.teamaurora.bayou_blues.mixin;

import com.teamaurora.enhanced_mushrooms.common.block.GlowshroomStemBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.violetmoon.quark.content.world.block.HugeGlowShroomBlock;
import org.violetmoon.quark.content.world.module.GlimmeringWealdModule;
import org.violetmoon.zeta.module.ZetaModule;

@Mixin(GlimmeringWealdModule.class)
public class GlimmeringWealdModuleMixin {
    @Redirect(
            method = "register",
            at = @At(value = "NEW", target = "org/violetmoon/quark/content/world/block/HugeGlowShroomBlock", remap = false),
            remap = false
    )
    private HugeGlowShroomBlock enhanced_mushrooms$createGlowShroomBlock(String name, ZetaModule module, boolean glowing) {
        if ("glow_shroom_stem".equals(name)) {
            GlowshroomStemBlock.beginConstruction();
            try {
                return new GlowshroomStemBlock(name, module);
            } finally {
                GlowshroomStemBlock.endConstruction();
            }
        }
        return new HugeGlowShroomBlock(name, module, glowing);
    }
}
