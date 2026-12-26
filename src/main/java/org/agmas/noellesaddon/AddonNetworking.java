package org.agmas.noellesaddon;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class AddonNetworking {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(AbilityTogglePayload.ID, AbilityTogglePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityTogglePayload.ID, (payload, context) -> AddonAbilities.toggle(context.player()));
    }
}
