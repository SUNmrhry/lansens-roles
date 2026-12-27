package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.event.BuildShopEntries;
import dev.doctor4t.wathe.api.event.CanSeeMoney;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.util.ShopEntry;
import net.minecraft.item.ItemStack;

public final class AddonShop {
    public static void register() {
        BuildShopEntries.EVENT.register((player, context) -> {
            GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
            if (AddonRoles.usesLieutenantShop(game, player)) {
                context.addEntry(new ShopEntry(new ItemStack(AddonItems.MILITARY_LOCKPICK), 75, ShopEntry.Type.TOOL));
            }
        });
        CanSeeMoney.EVENT.register(player -> {
            GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
            if (AddonAttendant.isAttendant(game, player) && AddonWorldSettings.KEY.get(player.getWorld()).attendant) {
                return CanSeeMoney.Result.ALLOW;
            }
            return null;
        });
    }
}
