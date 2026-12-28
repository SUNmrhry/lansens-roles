package org.agmas.noellesaddon.mixin;

import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.server.network.ServerItemCooldownManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesaddon.AddonAgent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemCooldownManager.class)
public class ItemCooldownManagerMixin {
    @ModifyVariable(method = "set", at = @At("HEAD"), argsOnly = true, index = 2)
    private int lansens_roles$reduceAgentCooldown(int duration) {
        if (duration <= 0 || AddonAgent.isRecalculating()) {
            return duration;
        }
        if ((Object) this instanceof ServerItemCooldownManager server) {
            ServerPlayerEntity player = ((ServerItemCooldownManagerAccessor) server).lansens_roles$getPlayer();
            if (AddonAgent.isAgent(player)) {
                return AddonAgent.reduceDuration(player, duration);
            }
        }
        return duration;
    }
}
