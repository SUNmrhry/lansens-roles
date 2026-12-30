package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatHudVisibilityMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void lansens_roles$hideChatHud(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
        if (game.getGameStatus() != GameWorldComponent.GameStatus.INACTIVE
                && GameFunctions.isPlayerPlayingAndAlive(client.player)
                && !client.player.isCreative()) {
            ci.cancel();
        }
    }
}
