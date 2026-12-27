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
            if (AddonAgent.isAgent(player)) {
                for (int i = 0; i < context.size(); i++) {
                    if ("knife".equals(context.getEntry(i).id())) {
                        context.setEntry(i, new ShopEntry.Builder("knife", new ItemStack(AddonItems.MILITARY_KNIFE), 80, ShopEntry.Type.WEAPON).build());
                        break;
                    }
                }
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
