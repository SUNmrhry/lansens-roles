package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesaddon.AddonAbilityStateComponent;
import org.agmas.noellesaddon.AddonAgent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void noellesaddon$agentNoKnockback(double strength, double x, double z, CallbackInfo ci) {
        if ((Object) this instanceof LivingEntity living) {
            DamageSource source = living.getRecentDamageSource();
            if (source != null && source.getAttacker() instanceof PlayerEntity attacker
                    && AddonAgent.isAgent(attacker) && attacker.getMainHandStack().isOf(WatheItems.KNIFE)) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void noellesaddon$holyDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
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
}
