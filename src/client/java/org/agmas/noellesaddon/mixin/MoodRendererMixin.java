package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.MoodRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.NoellesAddon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MoodRenderer.class)
public class MoodRendererMixin {
    private static final Identifier ADDON_FLAG = NoellesAddon.id("hud/flag");

    private static boolean noellesaddon$isAddonRole() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return false;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
        Role role = game.getRole(client.player);
        return role == AddonRoles.LIEUTENANT || role == AddonRoles.SOLDIER;
    }

    @Redirect(method = "renderCivilian", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
    private static void noellesaddon$civilianFlag(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        context.drawGuiTexture(noellesaddon$isAddonRole() ? ADDON_FLAG : texture, x, y, width, height);
    }

    @Redirect(method = "renderCivilian", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;hsvToRgb(FFF)I"))
    private static int noellesaddon$civilianMoodColor(float hue, float saturation, float value) {
        if (noellesaddon$isAddonRole()) {
            return AddonRoles.NEUTRAL_COLOR;
        }
        return MathHelper.hsvToRgb(hue, saturation, value);
    }

    @Redirect(method = "renderKiller", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
    private static void noellesaddon$killerFlag(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        context.drawGuiTexture(noellesaddon$isAddonRole() ? ADDON_FLAG : texture, x, y, width, height);
    }

    @Redirect(method = "renderKiller", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;hsvToRgb(FFF)I"))
    private static int noellesaddon$killerMoodColor(float hue, float saturation, float value) {
        if (noellesaddon$isAddonRole()) {
            return AddonRoles.NEUTRAL_COLOR;
        }
        return MathHelper.hsvToRgb(hue, saturation, value);
    }
}
