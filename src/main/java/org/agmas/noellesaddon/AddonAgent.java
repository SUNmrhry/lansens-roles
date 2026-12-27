package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.util.ShopEntry;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.noellesaddon.mixin.ItemCooldownEntryAccessor;
import org.agmas.noellesaddon.mixin.ItemCooldownManagerAccessor;
import org.agmas.noellesaddon.mixin.PlayerShopComponentAccessor;
import java.util.HashMap;
import java.util.Map;

public final class AddonAgent {
    private static boolean recalculating;

    private AddonAgent() {
    }

    public static boolean isAgent(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.AGENT);
    }

    public static boolean isRecalculating() {
        return recalculating;
    }

    public static int reduceDuration(PlayerEntity player, int duration) {
        if (duration <= 0) {
            return duration;
        }
        int percent = AddonAbilityStateComponent.KEY.get(player).agentCooldownReduction;
        if (percent <= 0) {
            return duration;
        }
        int reduced = (int) Math.ceil(duration * (100 - percent) / 100.0);
        return Math.max(1, reduced);
    }

    public static void onKnifeKill(ServerPlayerEntity victim, ServerPlayerEntity killer, Identifier deathReason) {
        if (deathReason == null || !deathReason.equals(GameConstants.DeathReasons.KNIFE)) {
            return;
        }
        if (!isAgent(killer)) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(killer.getWorld());
        int startPlayers = AddonWorldSettings.KEY.get(killer.getWorld()).startPlayerCount;
        if (startPlayers <= 0) {
            startPlayers = game.getAllPlayers().size();
        }
        int percent = (int) Math.ceil(300.0 / (startPlayers + 3));
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(killer);
        state.agentCooldownReduction = Math.min(100, state.agentCooldownReduction + percent);
        state.sync();
        int victimCoins = PlayerShopComponent.KEY.get(victim).getBalance();
        int gain = (int) Math.ceil(victimCoins * percent / 100.0);
        PlayerShopComponent.KEY.get(killer).addToBalance(gain);
        scaleCurrentItemCooldowns(killer, percent);
        scaleCurrentShopCooldowns(killer, percent);
    }

    public static void onShopPurchase(ServerPlayerEntity player, ShopEntry entry) {
        if (!isAgent(player)) {
            return;
        }
        int percent = AddonAbilityStateComponent.KEY.get(player).agentCooldownReduction;
        if (percent <= 0) {
            return;
        }
        PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
        Map<String, Integer> cooldowns = ((PlayerShopComponentAccessor) shop).getCooldowns();
        Integer current = cooldowns.get(entry.id());
        if (current != null && current > 0) {
            int reduced = (int) Math.ceil(current * (100 - percent) / 100.0);
            cooldowns.put(entry.id(), Math.max(1, reduced));
            shop.sync();
        }
    }

    private static void scaleCurrentItemCooldowns(PlayerEntity player, int percent) {
        ItemCooldownManager manager = player.getItemCooldownManager();
        ItemCooldownManagerAccessor accessor = (ItemCooldownManagerAccessor) manager;
        int now = accessor.getTick();
        Map<Item, Integer> remaining = new HashMap<>();
        for (Map.Entry<Item, ?> entry : accessor.getEntries().entrySet()) {
            int left = ((ItemCooldownEntryAccessor) entry.getValue()).getEndTick() - now;
            if (left > 0) {
                remaining.put(entry.getKey(), Math.max(1, (int) Math.ceil(left * (100 - percent) / 100.0)));
            }
        }
        recalculating = true;
        try {
            for (Map.Entry<Item, Integer> entry : remaining.entrySet()) {
                manager.set(entry.getKey(), entry.getValue());
            }
        } finally {
            recalculating = false;
        }
    }

    private static void scaleCurrentShopCooldowns(PlayerEntity player, int percent) {
        PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
        Map<String, Integer> cooldowns = ((PlayerShopComponentAccessor) shop).getCooldowns();
        for (Map.Entry<String, Integer> entry : cooldowns.entrySet()) {
            int left = entry.getValue();
            if (left > 0) {
                entry.setValue(Math.max(1, (int) Math.ceil(left * (100 - percent) / 100.0)));
            }
        }
        if (!cooldowns.isEmpty()) {
            shop.sync();
        }
    }
}
