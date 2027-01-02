package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;

import java.util.List;

public final class AddonSecurityGuard {
    public static final int COOLDOWN = 30 * 20;

    public static void giveStartingItems(ServerPlayerEntity player) {
        player.giveItemStack(new ItemStack(AddonItems.MILITARY_CROWBAR));
    }

    public static void use(ServerPlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!game.isRole(player, AddonRoles.SECURITY_GUARD) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.guardControlling) {
            stopControl(player, state, true);
            return;
        }
        if (state.guardCooldown > 0) {
            player.sendMessage(Text.translatable("hud.lansens_roles.guard.cooldown", (state.guardCooldown + 19) / 20).formatted(Formatting.RED), true);
            return;
        }
        List<DroneEntity> drones = findDrones(player);
        if (drones.isEmpty()) {
            player.sendMessage(Text.translatable("hud.lansens_roles.guard.no_drone").formatted(Formatting.RED), true);
            return;
        }
        state.guardControlling = true;
        state.guardDroneId = drones.get(0).getId();
        state.sync();
    }

    public static void stopControl(ServerPlayerEntity player, AddonAbilityStateComponent state, boolean setCooldown) {
        state.guardControlling = false;
        state.guardDroneId = -1;
        if (setCooldown && GameFunctions.isPlayerPlayingAndAlive(player)) {
            state.guardCooldown = COOLDOWN;
        }
        state.sync();
    }

    public static List<DroneEntity> findDrones(ServerPlayerEntity player) {
        List<DroneEntity> drones = player.getServerWorld().getEntitiesByClass(DroneEntity.class, player.getBoundingBox().expand(512.0), drone -> drone.ownedBy(player));
        drones.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
        return drones;
    }

    public static void handleSwitch(ServerPlayerEntity player, DroneSwitchPayload payload) {
        if (!GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.guardControlling) {
            return;
        }
        List<DroneEntity> drones = findDrones(player);
        if (drones.isEmpty()) {
            stopControl(player, state, true);
            return;
        }
        int current = 0;
        for (int i = 0; i < drones.size(); i++) {
            if (drones.get(i).getId() == state.guardDroneId) {
                current = i;
                break;
            }
        }
        int next = Math.floorMod(current + payload.direction(), drones.size());
        state.guardDroneId = drones.get(next).getId();
        state.sync();
    }

    public static void recallDrone(ServerPlayerEntity player, DroneEntity drone) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.guardControlling && state.guardDroneId == drone.getId()) {
            stopControl(player, state, false);
        }
        ItemStack stack = new ItemStack(AddonItems.DRONE);
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
        drone.discard();
    }

    public static void onDeath(ServerPlayerEntity victim) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(victim);
        if (state.guardControlling) {
            state.guardControlling = false;
            state.guardDroneId = -1;
            state.guardCooldown = COOLDOWN;
            state.sync();
        }
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.guardCooldown > 0) {
                state.guardCooldown--;
                if (state.guardCooldown % 20 == 0) {
                    state.sync();
                }
            }
            if (state.guardControlling
                    && (!GameFunctions.isPlayerPlayingAndAlive(player)
                    || !(player.getServerWorld().getEntityById(state.guardDroneId) instanceof DroneEntity))) {
                stopControl(player, state, GameFunctions.isPlayerPlayingAndAlive(player));
            }
        }
    }

    public static void clearDrones(ServerWorld world) {
        Box box = new Box(-30000000.0, world.getBottomY() - 64.0, -30000000.0, 30000000.0, world.getTopY(), 30000000.0);
        for (DroneEntity drone : world.getEntitiesByClass(DroneEntity.class, box, drone -> true)) {
            drone.discard();
        }
    }
}
