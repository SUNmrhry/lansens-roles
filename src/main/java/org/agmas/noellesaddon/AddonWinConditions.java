package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.CheckWinCondition;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class AddonWinConditions {
    public static void register() {
        CheckWinCondition.EVENT.register((world, game, currentStatus) -> {
            List<ServerPlayerEntity> alive = new ArrayList<>();
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (GameFunctions.isPlayerPlayingAndAlive(player)) {
                    alive.add(player);
                }
            }
            if (alive.isEmpty()) {
                return null;
            }
            boolean anyLieutenantSide = false;
            boolean allLieutenantSide = true;
            for (ServerPlayerEntity player : alive) {
                Role role = game.getRole(player);
                if (role == AddonRoles.LIEUTENANT || role == AddonRoles.SOLDIER) {
                    anyLieutenantSide = true;
                } else {
                    allLieutenantSide = false;
                }
            }
            if (!anyLieutenantSide) {
                return null;
            }
            if (!allLieutenantSide) {
                return CheckWinCondition.WinResult.block();
            }
            List<ServerPlayerEntity> lieutenantSide = new ArrayList<>();
            addRoleHolders(world, game, AddonRoles.LIEUTENANT, lieutenantSide);
            addRoleHolders(world, game, AddonRoles.SOLDIER, lieutenantSide);
            ServerPlayerEntity winner = null;
            for (ServerPlayerEntity player : lieutenantSide) {
                if (game.isRole(player, AddonRoles.LIEUTENANT) && GameFunctions.isPlayerPlayingAndAlive(player)) {
                    winner = player;
                    break;
                }
            }
            if (winner == null) {
                for (ServerPlayerEntity player : lieutenantSide) {
                    if (game.isRole(player, AddonRoles.LIEUTENANT)) {
                        winner = player;
                        break;
                    }
                }
            }
            if (winner == null) {
                winner = lieutenantSide.get(0);
            }
            List<ServerPlayerEntity> coWinners = new ArrayList<>();
            for (ServerPlayerEntity player : lieutenantSide) {
                if (player != winner) {
                    coWinners.add(player);
                }
            }
            return CheckWinCondition.WinResult.neutralWin(winner, coWinners);
        });
    }

    private static void addRoleHolders(ServerWorld world, GameWorldComponent game, Role role, List<ServerPlayerEntity> result) {
        for (UUID uuid : game.getAllWithRole(role)) {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(uuid);
            if (player != null) {
                result.add(player);
            }
        }
    }
}
