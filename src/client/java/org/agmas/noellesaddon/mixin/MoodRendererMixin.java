package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.MoodRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.agmas.noellesaddon.AddonAbilities;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.NoellesAddon;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MoodRenderer.class)
public class MoodRendererMixin {
    private static final Identifier ADDON_FLAG = NoellesAddon.id("hud/flag");
    private static final Identifier ARSONIST_FLAG = NoellesAddon.id("hud/flag_arsonist");
    private static final Identifier JESTER_FLAG = NoellesAddon.id("hud/flag_jester");
    private static final Identifier PATHOGEN_FLAG = NoellesAddon.id("hud/flag_pathogen");

    private static Role lansens_roles$role() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return null;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
        return game.getRole(client.player);
    }

    private static boolean lansens_roles$isAddonRole() {
        Role role = lansens_roles$role();
        return role == AddonRoles.LIEUTENANT || role == AddonRoles.SOLDIER;
    }

    private static Identifier lansens_roles$flag(Identifier original) {
        if (lansens_roles$isAddonRole()) {
            return ADDON_FLAG;
        }
        Role role = lansens_roles$role();
        if (role == AddonRoles.ARSONIST) {
            return ARSONIST_FLAG;
        }
        if (role != null && role.identifier().equals(AddonAbilities.JESTER_ID)) {
            return JESTER_FLAG;
        }
        if (role != null && role.identifier().equals(NoellesRolesCompat.PATHOGEN_ID)) {
            return PATHOGEN_FLAG;
        }
        return original;
    }

    @Redirect(method = "renderCivilian", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
    private static void lansens_roles$civilianFlag(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        context.drawGuiTexture(lansens_roles$flag(texture), x, y, width, height);
    }

    @Redirect(method = "renderCivilian", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;hsvToRgb(FFF)I"))
    private static int lansens_roles$civilianMoodColor(float hue, float saturation, float value) {
        if (lansens_roles$isAddonRole()) {
            return AddonRoles.NEUTRAL_COLOR;
        }
        return MathHelper.hsvToRgb(hue, saturation, value);
    }

    @Redirect(method = "renderKiller", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
    private static void lansens_roles$killerFlag(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        context.drawGuiTexture(lansens_roles$flag(texture), x, y, width, height);
    }

    @Redirect(method = "renderKiller", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;hsvToRgb(FFF)I"))
    private static int lansens_roles$killerMoodColor(float hue, float saturation, float value) {
        if (lansens_roles$isAddonRole()) {
            return AddonRoles.NEUTRAL_COLOR;
        }
        return MathHelper.hsvToRgb(hue, saturation, value);
    }
}
