package org.agmas.noellesaddon.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesaddon.AddonAbilityStateComponent;
import org.agmas.noellesaddon.AddonRobot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void lansens_roles$holyDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayerEntity player) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.holyTicks > 0) {
                if (amount >= player.getHealth() + player.getAbsorptionAmount()) {
                    state.holyAbsorbed = true;
                    state.sync();
                }
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void lansens_roles$robotNoSprint(boolean sprinting, CallbackInfo ci) {
        if (sprinting && (Object) this instanceof PlayerEntity player && AddonRobot.isRobot(player)) {
            ci.cancel();
        }
    }
}
