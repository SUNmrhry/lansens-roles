package org.agmas.noellesaddon;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class AddonSounds {
    public static final SoundEvent ARSONIST_MOONLIGHT = SoundEvent.of(NoellesAddon.id("arsonist_moonlight"));

    private AddonSounds() {
    }

    public static void register() {
        Registry.register(Registries.SOUND_EVENT, ARSONIST_MOONLIGHT.getId(), ARSONIST_MOONLIGHT);
    }
}
