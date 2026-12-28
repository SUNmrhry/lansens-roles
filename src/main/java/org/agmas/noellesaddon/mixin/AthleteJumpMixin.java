package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.Wathe;
import dev.doctor4t.wathe.cca.MapEnhancementsWorldComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesaddon.AddonAthlete;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class AthleteJumpMixin {
    @Inject(method = "tick()V", at = @At("TAIL"))
    private void lansens_roles$athleteJump(CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity player)) {
            return;
        }
        if (!AddonAthlete.isAthlete(player)) {
            return;
        }
        if (MapEnhancementsWorldComponent.KEY.get(player.getWorld()).getJumpConfig().allowed()) {
            return;
        }
        EntityAttributeInstance jumpAttr = player.getAttributeInstance(EntityAttributes.GENERIC_JUMP_STRENGTH);
        if (jumpAttr != null && jumpAttr.hasModifier(Wathe.id("disable_jump_modifier"))) {
            jumpAttr.removeModifier(Wathe.id("disable_jump_modifier"));
        }
    }
}
