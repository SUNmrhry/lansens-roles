package org.agmas.noellesaddon.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.agmas.noellesaddon.client.NoellesAddonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Shadow
    protected void setRotation(float yaw, float pitch) {
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void lansens_roles$droneView(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (NoellesAddonClient.isDroneControlling() && client.player != null) {
            this.setRotation(client.player.getYaw(tickDelta), client.player.getPitch(tickDelta));
        }
    }
}
