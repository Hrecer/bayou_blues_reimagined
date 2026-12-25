package com.teamaurora.bayou_blues.mixin.client;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 失聪真静音：本地玩家有"失聪"效果时，压低除音乐外的所有音量。
 *
 * <p>注入 {@code SoundEngine.calculateVolume(float, SoundSource)}——所有声音播放的必经之路
 * （把 音量 × 分类音量 后 clamp）。I 级 ×0.1（隐约可闻），II 级及以上 ×0（全静音）。
 * {@code SoundSource.MUSIC} 不处理，保留背景音乐；字幕不受音量影响，仍在。
 *
 * <p>效果按注册名惰性解析，避免 mixin 类在注册表就绪前硬依赖效果注册类。
 */
@Mixin(net.minecraft.client.sounds.SoundEngine.class)
public class SoundEngineMixin {

    @Unique
    private static MobEffect bayouBlues$deafnessEffect;

    @Inject(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", at = @At("RETURN"), cancellable = true)
    private void bayouBlues$deafnessMute(float volume, SoundSource source, CallbackInfoReturnable<Float> cir) {
        if (source == SoundSource.MUSIC) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        MobEffect deafnessEffect = bayouBlues$deafness();
        if (deafnessEffect == null) {
            return;
        }
        MobEffectInstance deafness = player.getEffect(deafnessEffect);
        if (deafness == null) {
            return;
        }
        float factor = deafness.getAmplifier() >= 1 ? 0.0F : 0.1F;
        cir.setReturnValue(cir.getReturnValueF() * factor);
    }

    private static MobEffect bayouBlues$deafness() {
        if (bayouBlues$deafnessEffect == null) {
            bayouBlues$deafnessEffect = ForgeRegistries.MOB_EFFECTS.getValue(ResourceLocation.fromNamespaceAndPath(BayouBlues.MOD_ID, "deafness"));
        }
        return bayouBlues$deafnessEffect;
    }
}
