package org.agmas.noellesaddon.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import org.agmas.noellesaddon.AddonProphet;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.caecorthus.sparkwitch.client.hud.WitchSkillHudRenderer")
public class SparkWitchHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void lansens_roles$hideProphetHud(DrawContext context, ClientPlayerEntity player, CallbackInfo ci) {
        if (AddonProphet.isProphet(player) && AddonClientSettings.prophet) {
            ci.cancel();
        }
    }
}
