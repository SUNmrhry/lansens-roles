package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.util.ShopEntry;
import dev.doctor4t.wathe.util.ShopUtils;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesaddon.AddonCount;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ShopUtils.class)
public abstract class ShopUtilsMixin {
    @Inject(method = "getShopEntriesForPlayer", at = @At("RETURN"))
    private static void lansens_roles$countPoisonDiscount(PlayerEntity player, CallbackInfoReturnable<List<ShopEntry>> cir) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!game.canUseKillerFeatures(player) || !AddonCount.isAnyCountAlive(game)) {
            return;
        }
        List<ShopEntry> entries = cir.getReturnValue();
        for (int i = 0; i < entries.size(); i++) {
            ShopEntry entry = entries.get(i);
            if (!"poison_vial".equals(entry.id()) && !"scorpion".equals(entry.id())) {
                continue;
            }
            int price = Math.max(0, entry.price() - 25);
            entries.set(i, new ShopEntry.Builder(entry.id(), entry.displayStack(), price, entry.type())
                    .actualStack(entry.getActualStack())
                    .cooldown(entry.cooldownTicks())
                    .initialCooldown(entry.initialCooldownTicks())
                    .stock(entry.maxStock())
                    .build());
        }
    }
}
