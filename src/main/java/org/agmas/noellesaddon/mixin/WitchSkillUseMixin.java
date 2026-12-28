package org.agmas.noellesaddon.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesaddon.AddonProphet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;
import java.util.UUID;

@Mixin(targets = "dev.caecorthus.sparkwitch.skill.WitchSkillUseService")
public class WitchSkillUseMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private static void lansens_roles$prophetUse(ServerPlayerEntity player, Optional<UUID> targetUuid, CallbackInfoReturnable<Boolean> cir) {
        if (AddonProphet.isProphet(player) && AddonProphet.isEnabled(player.getWorld())) {
            cir.setReturnValue(true);
        }
    }
}
