package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesaddon.AddonAgent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEntity.class)
public abstract class AgentKnockbackMixin {
    private boolean noellesaddon$cancelKnockback() {
        PlayerEntity player = (PlayerEntity) (Object) this;
        return AddonAgent.isAgent(player) && player.getMainHandStack().isOf(WatheItems.KNIFE);
    }

    @Redirect(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;takeKnockback(DDD)V", ordinal = 0))
    private void noellesaddon$cancelKnockbackFirst(LivingEntity target, double strength, double x, double z) {
        if (!this.noellesaddon$cancelKnockback()) {
            target.takeKnockback(strength, x, z);
        }
    }

    @Redirect(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;takeKnockback(DDD)V", ordinal = 1))
    private void noellesaddon$cancelKnockbackSecond(LivingEntity target, double strength, double x, double z) {
        if (!this.noellesaddon$cancelKnockback()) {
            target.takeKnockback(strength, x, z);
        }
    }

    @Redirect(method = "attack(Lnet/minecraft/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V", ordinal = 0))
    private void noellesaddon$cancelAddVelocity(Entity target, double x, double y, double z) {
        if (!this.noellesaddon$cancelKnockback()) {
            target.addVelocity(x, y, z);
        }
    }
}
