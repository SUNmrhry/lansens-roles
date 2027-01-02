package org.agmas.noellesaddon.mixin;

import net.minecraft.client.MinecraftClient;
import org.agmas.noellesaddon.client.NoellesAddonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void lansens_roles$droneView(CallbackInfo ci) {
        if (NoellesAddonClient.isDroneControlling()) {
            ci.cancel();
        }
    }
}
