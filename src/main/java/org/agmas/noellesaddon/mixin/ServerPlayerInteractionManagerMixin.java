package org.agmas.noellesaddon.mixin;

import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import org.agmas.noellesaddon.AddonItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayerInteractionManager.class)
public class ServerPlayerInteractionManagerMixin {
    @Redirect(method = "interactBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/ItemCooldownManager;isCoolingDown(Lnet/minecraft/item/Item;)Z"))
    private boolean lansens_roles$allowOpeningDuringCooldown(ItemCooldownManager manager, Item item) {
        return item != AddonItems.MILITARY_LOCKPICK && manager.isCoolingDown(item);
    }
}
