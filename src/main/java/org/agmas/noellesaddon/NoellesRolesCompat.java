package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.pathogen.InfectedPlayerComponent;
import org.agmas.noellesroles.pathogen.PathogenPlayerComponent;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;

public final class NoellesRolesCompat {
    public static void onAbility(ServerPlayerEntity player) {
        if (!AddonWorldSettings.KEY.get(player.getWorld()).pathogen) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!game.isRole(player, Noellesroles.PATHOGEN)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.pathogenSelfUsed) {
            return;
        }
        AbilityPlayerComponent ability = AbilityPlayerComponent.KEY.get(player);
        if (ability.getCooldown() > 0) {
            return;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(player) || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return;
        }
        state.pathogenSelfUsed = true;
        state.sync();
        InfectedPlayerComponent.KEY.get(player).setInfected(true, player.getUuid());
        ability.setCooldown(PathogenPlayerComponent.KEY.get(player).getBaseCooldownTicks());
    }
}
