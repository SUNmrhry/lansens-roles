package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Faction;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.api.event.KillPlayer;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class AddonSchrodingerCat {
    private AddonSchrodingerCat() {
    }

    public static KillPlayer.KillResult onKill(ServerPlayerEntity victim, ServerPlayerEntity killer, Identifier deathReason) {
        GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
        if (!game.isRole(victim, AddonRoles.SCHRODINGER_CAT)) {
            return null;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(victim);
        if (!state.schrodingerShield) {
            return null;
        }
        state.schrodingerShield = false;
        if (killer == null || killer == victim) {
            state.sync();
            return null;
        }
        Role killerRole = game.getRole(killer);
        if (killerRole == null) {
            state.sync();
            return null;
        }
        Faction faction = killerRole.getFaction();
        if (faction == Faction.KILLER) {
            game.addRole(victim, WatheRoles.KILLER);
            state.reset();
            notifyKiller(killer);
            return KillPlayer.KillResult.cancel();
        }
        if (faction == Faction.CIVILIAN) {
            game.addRole(victim, AddonRoles.AUXILIARY_POLICE);
            state.reset();
            state.auxiliaryCooldown = AddonAuxiliary.INITIAL_COOLDOWN;
            state.sync();
            AddonAuxiliary.checkRevolver(victim);
            notifyKiller(killer);
            return KillPlayer.KillResult.cancel();
        }
        state.sync();
        return KillPlayer.KillResult.allow();
    }

    private static void notifyKiller(ServerPlayerEntity killer) {
        killer.playSoundToPlayer(SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        ServerPlayNetworking.send(killer, new CenterMessageS2CPayload("hud.lansens_roles.schrodinger_cat.converted"));
    }
}
