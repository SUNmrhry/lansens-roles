package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.client.WatheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.agmas.noellesaddon.AddonRoles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.doctor4t.wathe.client.gui.MoodRenderer$TaskRenderer")
public abstract class MoodTaskRendererMixin {
    @Shadow public Text text;

    @Inject(method = "tick", at = @At("RETURN"))
    private void lansens_roles$taskText(PlayerMoodComponent.TrainTask present, float delta, boolean isFakeMood, CallbackInfoReturnable<Boolean> cir) {
        if (present == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || WatheClient.gameComponent == null) {
            return;
        }
        Role role = WatheClient.gameComponent.getRole(client.player);
        if (role == AddonRoles.LIEUTENANT) {
            this.text = Text.translatable("task.fake").append(Text.translatable("task." + present.getName()));
        } else if (role == AddonRoles.SOLDIER) {
            this.text = Text.translatable("task.lansens_roles.soldier").append(Text.translatable("task." + present.getName()));
        }
    }
}
