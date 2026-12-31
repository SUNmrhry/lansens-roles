package org.agmas.noellesaddon.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.agmas.noellesaddon.client.NoellesAddonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void lansens_roles$droneInput(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (NoellesAddonClient.isDroneControlling()) {
            Input input = (Input) (Object) this;
            input.movementForward = 0.0F;
            input.movementSideways = 0.0F;
            input.jumping = false;
            input.sneaking = false;
        }
    }
}
