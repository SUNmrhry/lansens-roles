package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Faction;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.api.event.KillPlayer;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class AddonSchrodingerCat {
    private AddonSchrodingerCat() {
    }

    public static KillPlayer.KillResult onKill(ServerPlayerEntity victim, ServerPlayerEntity killer, Identifier deathReason) {
        if (!GameConstants.DeathReasons.KNIFE.equals(deathReason) && !GameConstants.DeathReasons.GUN.equals(deathReason)) {
            return null;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
        if (!game.isRole(victim, AddonRoles.SCHRODINGER_CAT)) {
            return null;
        }
        if (killer == null || killer == victim) {
            return null;
        }
        Role killerRole = game.getRole(killer);
        if (killerRole == null) {
            return null;
        }
        Faction faction = killerRole.getFaction();
        if (faction == Faction.KILLER) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(victim);
            game.addRole(victim, WatheRoles.KILLER);
            state.reset();
            return KillPlayer.KillResult.cancel();
        }
        if (faction == Faction.CIVILIAN) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(victim);
            game.addRole(victim, AddonRoles.AUXILIARY_POLICE);
            state.reset();
            state.auxiliaryCooldown = AddonAuxiliary.INITIAL_COOLDOWN;
            state.sync();
            AddonAuxiliary.checkRevolver(victim);
            return KillPlayer.KillResult.cancel();
        }
        if (faction == Faction.NEUTRAL) {
            return KillPlayer.KillResult.allow();
        }
        return null;
    }
}
