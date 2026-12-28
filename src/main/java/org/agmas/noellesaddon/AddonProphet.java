package org.agmas.noellesaddon;

import dev.caecorthus.sparkwitch.component.WitchPlayerComponent;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;
import java.util.UUID;

public final class AddonProphet {
    public static final Identifier ROLE_ID = Identifier.of("sparkwitch", "prophet");
    public static final int COOLDOWN = 90 * 20;
    public static final int SPECTATE_TICKS = 15 * 20;
    public static final int CORPSE_HIGHLIGHT_TICKS = 60 * 20;
    public static final int COST = 100;

    private AddonProphet() {
    }

    public static boolean isProphet(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        Role role = game.getRole(player);
        return role != null && role.identifier().equals(ROLE_ID);
    }

    public static boolean isEnabled(World world) {
        return AddonWorldSettings.KEY.get(world).prophet;
    }

    public static int getCooldown(PlayerEntity player) {
        return WitchPlayerComponent.KEY.get(player).getCooldownTicks();
    }

    public static boolean isSpectating(PlayerEntity player) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        return isEnabled(player.getWorld()) && state.prophetSpectateTicks > 0 && state.prophetTarget != null;
    }

    public static void use(ServerPlayerEntity player, UUID selectedTarget) {
        if (!isEnabled(player.getWorld())) {
            return;
        }
        if (!isProphet(player) || !GameFunctions.isPlayerPlayingAndAlive(player)
                || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.prophetSpectateTicks > 0) {
            stopSpectate(player, state);
            return;
        }
        if (getCooldown(player) > 0) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        if (state.prophetMarked && state.prophetTarget != null) {
            ServerPlayerEntity marked = server.getPlayerManager().getPlayer(state.prophetTarget);
            if (marked != null && GameFunctions.isPlayerPlayingAndAlive(marked)) {
                PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
                if (shop.getBalance() < COST) {
                    return;
                }
                shop.addToBalance(-COST);
                state.prophetSpectateTicks = SPECTATE_TICKS;
                state.sync();
                return;
            }
            state.prophetMarked = false;
            state.prophetTarget = null;
            state.sync();
        }
        if (selectedTarget == null) {
            return;
        }
        ServerPlayerEntity target = server.getPlayerManager().getPlayer(selectedTarget);
        if (target == null || target == player
                || !GameFunctions.isPlayerPlayingAndAlive(target)
                || !player.canSee(target)
                || player.squaredDistanceTo(target) > 9.0) {
            return;
        }
        state.prophetMarked = true;
        state.prophetTarget = selectedTarget;
        state.prophetCorpseTarget = null;
        state.prophetCorpseTicks = 0;
        state.sync();
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (!isEnabled(player.getWorld())) {
                if (state.prophetMarked || state.prophetTarget != null || state.prophetSpectateTicks > 0
                        || state.prophetCorpseTarget != null || state.prophetCorpseTicks > 0) {
                    state.prophetMarked = false;
                    state.prophetTarget = null;
                    state.prophetSpectateTicks = 0;
                    state.prophetCorpseTarget = null;
                    state.prophetCorpseTicks = 0;
                    state.sync();
                }
                continue;
            }
            if (state.prophetCorpseTicks > 0) {
                state.prophetCorpseTicks--;
                if (state.prophetCorpseTicks <= 0) {
                    state.prophetCorpseTicks = 0;
                    state.prophetCorpseTarget = null;
                    state.sync();
                }
            }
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
        if (!isEnabled(victim.getWorld())) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
        for (ServerPlayerEntity player : victim.getServer().getPlayerManager().getPlayerList()) {
            if (!isProphet(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
                continue;
            }
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (!state.prophetMarked || !victim.getUuid().equals(state.prophetTarget)) {
                continue;
            }
            state.prophetCorpseTarget = victim.getUuid();
            state.prophetCorpseTicks = CORPSE_HIGHLIGHT_TICKS;
            Role killerRole = killer == null ? null : game.getRole(killer);
            String killerKey;
            int killerColor;
            if (killerRole == null) {
                killerKey = "hud.lansens_roles.unknown_killer";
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
