package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.index.WatheBlocks;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import org.agmas.noellesaddon.DroneDoorPayload;
import org.agmas.noellesaddon.client.NoellesAddonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void lansens_roles$droneDoor(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (!NoellesAddonClient.isDroneControlling()) {
            return;
        }
        if (client.world != null && client.crosshairTarget instanceof BlockHitResult hit) {
            BlockState state = client.world.getBlockState(hit.getBlockPos());
            if (state.isOf(WatheBlocks.SMALL_GLASS_DOOR)) {
                ClientPlayNetworking.send(new DroneDoorPayload(hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ()));
            }
        }
        ci.cancel();
    }
}
