package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public final class AddonAttendant {
    public static final Identifier ROLE_ID = Identifier.of("noellesroles", "attendant");
    public static final int INITIAL_COOLDOWN = 60 * 20;
    public static final int COOLDOWN = 90 * 20;
    public static final int COST = 150;

    public static boolean isAttendant(GameWorldComponent game, PlayerEntity player) {
        Role role = game.getRole(player);
        return role != null && role.identifier().equals(ROLE_ID);
    }

    public static void inspect(ServerPlayerEntity player, int targetId) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!isAttendant(game, player) || !AddonWorldSettings.KEY.get(player.getWorld()).attendant) {
            return;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.attendantCooldown > 0) {
            return;
        }
        Entity entity = player.getWorld().getEntityById(targetId);
        if (!(entity instanceof ServerPlayerEntity target) || target == player || !GameFunctions.isPlayerPlayingAndAlive(target)) {
            return;
        }
        PlayerInventory inventory = target.getInventory();
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (!inventory.getStack(i).isEmpty()) {
                slots.add(i);
            }
        }
        if (slots.isEmpty()) {
            return;
        }
        PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
        if (shop.getBalance() < COST) {
            return;
        }
        shop.addToBalance(-COST);
        state.attendantCooldown = COOLDOWN;
        state.sync();
        ItemStack revealed = inventory.getStack(slots.get(player.getRandom().nextInt(slots.size()))).copy();
        ServerPlayNetworking.send(player, new AttendantInspectS2CPayload(revealed));
    }
}
