package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.event.BuildShopEntries;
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
    }
}
