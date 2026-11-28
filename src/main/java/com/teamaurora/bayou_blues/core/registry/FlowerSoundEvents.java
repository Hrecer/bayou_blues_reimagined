package com.teamaurora.bayou_blues.core.registry;

import com.teamaurora.bayou_blues.core.BayouBlues;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 音效事件。当前只有尖啸者的受伤/尖叫/死亡三条。 */
public class FlowerSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BayouBlues.MOD_ID);

    public static final RegistryObject<SoundEvent> SCREECHER_HURT = registerSound("screecher_hurt");
    public static final RegistryObject<SoundEvent> SCREECHER_SCREECH = registerSound("screecher_screech");
    public static final RegistryObject<SoundEvent> SCREECHER_DEATH = registerSound("screecher_death");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(BayouBlues.location(name)));
    }
}
