package org.agmas.noellesaddon.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InGameHud.class, priority = 1100)
public class NoellesRolesHudMixin {
    @Inject(method = "partyAnimalHud", at = @At("HEAD"), cancellable = true, require = 0)
    private void lansens_roles$hidePartyAnimalHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (AddonClientSettings.partyAnimal) {
            ci.cancel();
        }
    }

    @Inject(method = "silencerHud", at = @At("HEAD"), cancellable = true, require = 0)
    private void lansens_roles$hideSilencerHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (AddonClientSettings.silencer) {
            ci.cancel();
        }
    }
}
