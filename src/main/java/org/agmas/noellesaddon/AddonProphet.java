package org.agmas.noellesaddon;

import dev.caecorthus.sparkwitch.component.WitchPlayerComponent;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public final class AddonProphet {
    public static final Identifier ROLE_ID = Identifier.of("sparkwitch", "prophet");
    public static final int COOLDOWN = 90 * 20;
    public static final int SPECTATE_TICKS = 15 * 20;
    public static final int COST = 100;
    public static final double MARK_RANGE = 3.0;

    private AddonProphet() {
    }

    public static boolean isProphet(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        Role role = game.getRole(player);
        return role != null && role.identifier().equals(ROLE_ID);
    }

    public static int getCooldown(PlayerEntity player) {
        return WitchPlayerComponent.KEY.get(player).getCooldownTicks();
    }

    public static boolean isSpectating(PlayerEntity player) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        return state.prophetSpectateTicks > 0 && state.prophetTarget != null;
    }

    public static boolean use(ServerPlayerEntity player) {
        if (!isProphet(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return false;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.prophetSpectateTicks > 0) {
            stopSpectate(player, state);
            return true;
        }
        if (getCooldown(player) > 0) {
            return true;
        }
        if (state.prophetMarked && state.prophetTarget != null) {
            PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
            if (shop.getBalance() < COST) {
                return true;
            }
            shop.addToBalance(-COST);
            state.prophetSpectateTicks = SPECTATE_TICKS;
            state.sync();
            return true;
        }
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof ServerPlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target),
                MARK_RANGE);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof ServerPlayerEntity target) {
            state.prophetMarked = true;
            state.prophetTarget = target.getUuid();
            state.sync();
        }
        return true;
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.prophetSpectateTicks <= 0) {
                continue;
            }
            ServerPlayerEntity target = state.prophetTarget == null ? null : server.getPlayerManager().getPlayer(state.prophetTarget);
            if (!isProphet(player) || !GameFunctions.isPlayerPlayingAndAlive(player)
                    || target == null || !GameFunctions.isPlayerPlayingAndAlive(target)) {
                stopSpectate(player, state);
                continue;
            }
            state.prophetSpectateTicks--;
            if (state.prophetSpectateTicks <= 0) {
                stopSpectate(player, state);
            } else {
                state.sync();
            }
        }
    }

    public static void onKill(ServerPlayerEntity victim, ServerPlayerEntity killer) {
        GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
        for (ServerPlayerEntity player : victim.getServer().getPlayerManager().getPlayerList()) {
            if (!isProphet(player)) {
                continue;
            }
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (!state.prophetMarked || !victim.getUuid().equals(state.prophetTarget)) {
                continue;
            }
            Role killerRole = killer == null ? null : game.getRole(killer);
            String killerKey;
            int killerColor;
            if (killerRole == null) {
                killerKey = "hud.noellesaddon.unknown_killer";
                killerColor = 0xAAAAAA;
            } else {
                killerKey = "announcement.role." + killerRole.identifier().getPath().toLowerCase();
                killerColor = killerRole.color();
            }
            ServerPlayNetworking.send(player, new ProphetDeathS2CPayload(victim.getDisplayName().getString(), killerKey, killerColor));
            player.playSoundToPlayer(SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.0F, 1.0F);
            if (state.prophetSpectateTicks > 0) {
                stopSpectate(player, state);
            } else {
                state.prophetMarked = false;
                state.prophetTarget = null;
                state.sync();
            }
        }
    }

    private static void stopSpectate(ServerPlayerEntity player, AddonAbilityStateComponent state) {
        state.prophetSpectateTicks = 0;
        state.prophetMarked = false;
        state.prophetTarget = null;
        state.sync();
        if (isProphet(player) && GameFunctions.isPlayerPlayingAndAlive(player)) {
            WitchPlayerComponent.KEY.get(player).setCooldownTicks(COOLDOWN);
        }
    }
}
