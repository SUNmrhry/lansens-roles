package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;

public final class AddonAthlete {
    public static final int INITIAL_COOLDOWN = 60 * 20;
    public static final int COOLDOWN = 90 * 20;
    public static final int NO_TARGET_COOLDOWN = 15 * 20;
    public static final int BUFF_TICKS = 10 * 20;

    private AddonAthlete() {
    }

    public static boolean isAthlete(PlayerEntity player) {
        return GameFunctions.isPlayerPlayingAndAlive(player)
                && GameWorldComponent.KEY.get(player.getWorld()).isRole(player, AddonRoles.ATHLETE);
    }

    public static void use(ServerPlayerEntity player) {
        if (!GameFunctions.isPlayerPlayingAndAlive(player) || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return;
        }
        if (!GameWorldComponent.KEY.get(player.getWorld()).isRole(player, AddonRoles.ATHLETE)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.athleteCarried != null) {
            drop(player);
            return;
        }
        if (state.athleteCooldown > 0) {
            player.sendMessage(Text.translatable("hud.lansens_roles.athlete.cooldown", (state.athleteCooldown + 19) / 20).formatted(Formatting.RED), true);
            return;
        }
        ServerPlayerEntity target = findTarget(player);
        if (target == null) {
            player.sendMessage(Text.translatable("hud.lansens_roles.athlete.no_target").formatted(Formatting.RED), true);
            state.athleteCooldown = NO_TARGET_COOLDOWN;
            state.sync();
            return;
        }
        if (target.startRiding(player, true)) {
            state.athleteCarried = target.getUuid();
            state.sync();
        }
    }

    public static void drop(ServerPlayerEntity athlete) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(athlete);
        if (state.athleteCarried == null) {
            return;
        }
        ServerPlayerEntity carried = athlete.getServer().getPlayerManager().getPlayer(state.athleteCarried);
        if (carried != null && carried.getVehicle() == athlete) {
            carried.stopRiding();
        }
        state.athleteCarried = null;
        if (GameFunctions.isPlayerPlayingAndAlive(athlete)) {
            state.athleteCooldown = COOLDOWN;
        }
        state.sync();
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.athleteCarried == null) {
                continue;
            }
            ServerPlayerEntity carried = server.getPlayerManager().getPlayer(state.athleteCarried);
            boolean valid = GameFunctions.isPlayerPlayingAndAlive(player) && carried != null
                    && GameFunctions.isPlayerPlayingAndAlive(carried) && carried.getVehicle() == player;
            if (valid) {
                continue;
            }
            if (carried != null && carried.getVehicle() == player) {
                carried.stopRiding();
            }
            state.athleteCarried = null;
            if (GameFunctions.isPlayerPlayingAndAlive(player)) {
                state.athleteCooldown = COOLDOWN;
            }
            state.sync();
        }
    }

    private static ServerPlayerEntity findTarget(ServerPlayerEntity player) {
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof ServerPlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 3.0);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof ServerPlayerEntity target) {
            return target;
        }
        return null;
    }
}
