package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesroles.ModEffects;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;

public final class AddonAthlete {
    public static final int INITIAL_COOLDOWN = 40 * 20;
    public static final int COOLDOWN = 90 * 20;
    public static final int BUFF_TICKS = 10 * 20;

    private AddonAthlete() {
    }

    public static boolean isAthlete(PlayerEntity player) {
        return GameFunctions.isPlayerPlayingAndAlive(player)
                && dev.doctor4t.wathe.cca.GameWorldComponent.KEY.get(player.getWorld()).isRole(player, AddonRoles.ATHLETE);
    }

    public static void use(ServerPlayerEntity player) {
        if (!GameFunctions.isPlayerPlayingAndAlive(player) || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return;
        }
        if (!dev.doctor4t.wathe.cca.GameWorldComponent.KEY.get(player.getWorld()).isRole(player, AddonRoles.ATHLETE)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.athleteCooldown > 0) {
            return;
        }
        state.athleteCooldown = COOLDOWN;
        state.sync();
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, BUFF_TICKS, 2));
        player.addStatusEffect(new StatusEffectInstance(ModEffects.NO_COLLISION, BUFF_TICKS, 0, false, false, true));
    }
}
