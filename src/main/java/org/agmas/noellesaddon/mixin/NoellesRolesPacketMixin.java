package org.agmas.noellesaddon.mixin;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.agmas.noellesaddon.AddonWorldSettings;
import org.agmas.noellesroles.packet.PartyAnimalBuzzC2SPacket;
import org.agmas.noellesroles.packet.SilencerSilenceC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "org.agmas.noellesroles.Noellesroles")
public class NoellesRolesPacketMixin {
    @Inject(method = "lambda$registerPackets$12", at = @At("HEAD"), cancellable = true, require = 0)
    private static void lansens_roles$cancelSilencer(SilencerSilenceC2SPacket payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (AddonWorldSettings.KEY.get(context.player().getWorld()).silencer) {
            ci.cancel();
        }
    }

    @Inject(method = "lambda$registerPackets$13", at = @At("HEAD"), cancellable = true, require = 0)
    private static void lansens_roles$cancelPartyAnimal(PartyAnimalBuzzC2SPacket payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (AddonWorldSettings.KEY.get(context.player().getWorld()).partyAnimal) {
            ci.cancel();
        }
    }
}
