package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.pathogen.InfectedPlayerComponent;
import org.agmas.noellesroles.pathogen.PathogenPlayerComponent;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;

public final class NoellesRolesCompat {
    public static final Identifier PATHOGEN_ID = Identifier.of("noellesroles", "pathogen");
    public static final Identifier SILENCER_ID = Identifier.of("noellesroles", "silencer");
    public static final Identifier PARTY_ANIMAL_ID = Identifier.of("noellesroles", "party_animal");

    public static boolean isRole(PlayerEntity player, Identifier id) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        Role role = game.getRole(player);
        return role != null && role.identifier().equals(id);
    }

    public static boolean isPathogen(PlayerEntity player) {
        return isRole(player, PATHOGEN_ID);
    }

    public static boolean isSilencer(PlayerEntity player) {
        return isRole(player, SILENCER_ID);
    }

    public static boolean isPartyAnimal(PlayerEntity player) {
        return isRole(player, PARTY_ANIMAL_ID);
    }

    public static int getAbilityCooldown(PlayerEntity player) {
        return AbilityPlayerComponent.KEY.get(player).getCooldown();
    }

    public static boolean hasValidTarget(PlayerEntity player) {
        for (PlayerEntity target : player.getWorld().getPlayers()) {
            if (target == player) {
                continue;
            }
            if (!GameFunctions.isPlayerPlayingAndAlive(target)) {
                continue;
            }
            if (InfectedPlayerComponent.KEY.get(target).isInfected()) {
                continue;
            }
            if (!player.canSee(target)) {
                continue;
            }
            if (player.squaredDistanceTo(target) < 9.0) {
                return true;
            }
        }
        return false;
    }

    public static void useAbility(ServerPlayerEntity player) {
        if (!AddonWorldSettings.KEY.get(player.getWorld()).pathogen) {
            return;
        }
        if (!isPathogen(player)) {
            return;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(player) || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return;
        }
        AbilityPlayerComponent ability = AbilityPlayerComponent.KEY.get(player);
        if (ability.getCooldown() > 0) {
            return;
        }
        PlayerEntity nearest = null;
        double nearestDistance = 9.0;
        for (PlayerEntity target : player.getWorld().getPlayers()) {
            if (target == player) {
                continue;
            }
            if (!GameFunctions.isPlayerPlayingAndAlive(target)) {
                continue;
            }
            if (InfectedPlayerComponent.KEY.get(target).isInfected()) {
                continue;
            }
            if (!player.canSee(target)) {
                continue;
            }
            double distance = player.squaredDistanceTo(target);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = target;
            }
        }
        if (nearest != null) {
            InfectedPlayerComponent.KEY.get(nearest).setInfected(true, player.getUuid());
            ability.setCooldown(PathogenPlayerComponent.KEY.get(player).getBaseCooldownTicks());
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.pathogenSelfUsed) {
            return;
        }
        state.pathogenSelfUsed = true;
        state.sync();
        InfectedPlayerComponent.KEY.get(player).setInfected(true, player.getUuid());
        ability.setCooldown(PathogenPlayerComponent.KEY.get(player).getBaseCooldownTicks());
    }
}
