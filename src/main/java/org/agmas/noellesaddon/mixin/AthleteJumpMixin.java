package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.MapEnhancementsWorldComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesaddon.AddonAthlete;
import org.agmas.noellesaddon.NoellesAddon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class AthleteJumpMixin {
    @Unique
    private static final EntityAttributeModifier ATHLETE_JUMP_MODIFIER = new EntityAttributeModifier(
            NoellesAddon.id("athlete_jump_modifier"), 1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void noellesaddon$athleteJump(CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity player)) {
            return;
        }
        EntityAttributeInstance jumpAttr = player.getAttributeInstance(EntityAttributes.GENERIC_JUMP_STRENGTH);
        if (jumpAttr == null) {
            return;
        }
        boolean needsBoost = AddonAthlete.isAthlete(player)
                && !MapEnhancementsWorldComponent.KEY.get(player.getWorld()).getJumpConfig().allowed();
        boolean has = jumpAttr.hasModifier(ATHLETE_JUMP_MODIFIER.id());
        if (needsBoost && !has) {
            jumpAttr.addTemporaryModifier(ATHLETE_JUMP_MODIFIER);
        } else if (!needsBoost && has) {
            jumpAttr.removeModifier(ATHLETE_JUMP_MODIFIER.id());
        }
    }
}
