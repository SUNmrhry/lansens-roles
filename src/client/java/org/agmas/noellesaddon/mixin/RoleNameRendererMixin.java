package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.client.gui.RoleNameRenderer;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.util.Formatting;

@Mixin(RoleNameRenderer.class)
public class RoleNameRendererMixin {
    @Redirect(method = "renderHud", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;getDisplayName()Lnet/minecraft/text/Text;"))
    private static Text lansens_roles$edictName(PlayerEntity target) {
        if (AddonClientSettings.edictTicks > 0) {
            return Text.literal("X".repeat(8)).styled(style -> style.withFormatting(Formatting.OBFUSCATED));
        }
        return target.getDisplayName();
    }

    @Inject(method = "renderHud", at = @At("TAIL"))
    private static void lansens_roles$renderRelationLabel(TextRenderer renderer, ClientPlayerEntity player, DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!game.isRunning()) {
            return;
        }
        Role viewerRole = game.getRole(player);
        if (viewerRole != AddonRoles.LIEUTENANT && viewerRole != AddonRoles.SOLDIER) {
            return;
        }
        if (player.getWorld().getLightLevel(LightType.BLOCK, BlockPos.ofFloored(player.getEyePos())) < 3
                && player.getWorld().getLightLevel(LightType.SKY, BlockPos.ofFloored(player.getEyePos())) < 10) {
            return;
        }
        float range = WatheClient.canSeeSpectatorInformation() ? 8.0F : 2.0F;
        if (!(ProjectileUtil.getCollision(player, entity -> entity instanceof PlayerEntity, range) instanceof EntityHitResult hit)) {
            return;
        }
        if (!(hit.getEntity() instanceof PlayerEntity target) || !GameFunctions.isPlayerPlayingAndAlive(target)) {
            return;
        }
        Role targetRole = game.getRole(target);
        String key;
        if (viewerRole == AddonRoles.LIEUTENANT && targetRole == AddonRoles.SOLDIER) {
            key = "hud.lansens_roles.relation.subordinate";
        } else if (viewerRole == AddonRoles.SOLDIER && targetRole == AddonRoles.LIEUTENANT) {
            key = "hud.lansens_roles.relation.superior";
        } else {
            return;
        }
        Text label = Text.translatable(key);
        context.getMatrices().push();
        context.getMatrices().translate(context.getScaledWindowWidth() / 2.0F, context.getScaledWindowHeight() / 2.0F + 6.0F, 0.0F);
        context.getMatrices().scale(0.6F, 0.6F, 1.0F);
        context.drawTextWithShadow(renderer, label, -renderer.getWidth(label) / 2, 27, AddonRoles.NEUTRAL_COLOR);
        context.getMatrices().pop();
    }
}
