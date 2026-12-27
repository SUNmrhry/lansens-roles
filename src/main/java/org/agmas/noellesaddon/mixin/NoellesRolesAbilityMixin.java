package org.agmas.noellesaddon.mixin;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.agmas.noellesroles.packet.AbilityC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "org.agmas.noellesroles.Noellesroles")
public class NoellesRolesAbilityMixin {
    @Inject(
            method = "lambda$registerPackets$5(Lorg/agmas/noellesroles/packet/AbilityC2SPacket;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V",
            at = @At("TAIL")
    )
    private static void noellesaddon$selfInfect(AbilityC2SPacket payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
            NoellesRolesCompat.onAbility(context.player());
        }
    }
}
