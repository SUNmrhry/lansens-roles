package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.event.BuildShopEntries;
import dev.doctor4t.wathe.api.event.CanSeeMoney;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.util.ShopEntry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.agmas.noellesroles.ModEffects;

import java.util.List;

public final class AddonShop {
    public static void register() {
        BuildShopEntries.EVENT.register((player, context) -> {
            GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
            if (AddonRoles.usesLieutenantShop(game, player)) {
                context.addEntry(new ShopEntry(new ItemStack(AddonItems.MILITARY_REVOLVER), 100, ShopEntry.Type.WEAPON));
            }
            if (AddonRoles.usesLieutenantShop(game, player) || game.isRole(player, AddonRoles.ARSONIST)) {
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
            if (game.isRole(player, AddonRoles.SECURITY_GUARD)) {
                ItemStack display = new ItemStack(AddonItems.DRONE);
                display.set(DataComponentTypes.CUSTOM_NAME, Text.translatable(AddonSecurityGuard.hasDrone(player)
                        ? "item.lansens_roles.drone_charge"
                        : "item.lansens_roles.drone_charge.unavailable"));
                display.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                        Text.translatable("item.lansens_roles.drone_charge.lore").formatted(Formatting.GRAY))));
                context.addEntry(new ShopEntry.Builder("guard_drone_charge", display, AddonSecurityGuard.CHARGE_COST, ShopEntry.Type.TOOL)
                        .onBuy(AddonSecurityGuard::charge)
                        .build());
            }
            if (game.isRole(player, AddonRoles.ATHLETE)) {
                ItemStack display = new ItemStack(Items.SUGAR);
                display.set(DataComponentTypes.CUSTOM_NAME, Text.translatable("item.lansens_roles.athlete_buff"));
                display.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                        Text.translatable("item.lansens_roles.athlete_buff.lore").formatted(Formatting.GRAY))));
                context.addEntry(new ShopEntry.Builder("athlete_buff", display, 150, ShopEntry.Type.TOOL)
                        .onBuy(p -> {
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, AddonAthlete.BUFF_TICKS, 2));
                            p.addStatusEffect(new StatusEffectInstance(ModEffects.NO_COLLISION, AddonAthlete.BUFF_TICKS, 0, false, false, true));
                            p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, AddonAthlete.BUFF_TICKS, 1));
                            return true;
                        })
                        .build());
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
