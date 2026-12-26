package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.CheckWinCondition;
import dev.doctor4t.wathe.game.GameFunctions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;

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
            ServerPlayerEntity winner = null;
            List<ServerPlayerEntity> coWinners = new ArrayList<>();
            for (ServerPlayerEntity player : alive) {
                if (game.isRole(player, AddonRoles.LIEUTENANT) && winner == null) {
                    winner = player;
                }
            }
            for (ServerPlayerEntity player : alive) {
                if (player != winner) {
                    coWinners.add(player);
                }
            }
            if (winner == null) {
                winner = coWinners.remove(0);
            }
            return CheckWinCondition.WinResult.neutralWin(winner, coWinners);
        });
    }
}
