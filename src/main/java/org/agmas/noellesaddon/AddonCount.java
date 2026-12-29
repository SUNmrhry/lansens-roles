package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.UUID;

public final class AddonCount {
    public static final int INITIAL_COOLDOWN = 90 * 20;
    public static final int COOLDOWN = 120 * 20;
    public static final int EDICT_TICKS = 40 * 20;

    private AddonCount() {
    }

    public static boolean isCount(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.COUNT);
    }

    public static boolean isEdictActive(World world) {
        return AddonWorldSettings.KEY.get(world).edictTicks > 0;
    }

    public static boolean isAnyCountAlive(GameWorldComponent game) {
        for (UUID uuid : game.getAllWithRole(AddonRoles.COUNT)) {
            if (!game.isPlayerDead(uuid)) {
                return true;
            }
        }
        return false;
    }

    public static void use(ServerPlayerEntity player) {
        if (!isCount(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.countCooldown > 0) {
            player.sendMessage(Text.translatable("hud.lansens_roles.count.cooldown", (state.countCooldown + 19) / 20).formatted(Formatting.RED), true);
            return;
        }
        ServerWorld world = player.getServerWorld();
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
        if (settings.edictTicks > 0) {
            return;
        }
        settings.edictTicks = EDICT_TICKS;
        state.countCooldown = COOLDOWN;
        state.sync();
        broadcastEdict(world);
    }

    public static void tick(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
            if (settings.edictTicks > 0) {
                settings.edictTicks--;
                if (settings.edictTicks == 0) {
                    broadcastEdict(world);
                }
            }
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.countCooldown > 0) {
                state.countCooldown--;
                if (state.countCooldown % 20 == 0) {
                    state.sync();
                }
            }
        }
    }

    public static void onDeath(ServerPlayerEntity victim, Identifier deathReason) {
        if (!GameConstants.DeathReasons.POISON.equals(deathReason)) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
        if (!isAnyCountAlive(game)) {
            return;
        }
        for (ServerPlayerEntity player : victim.getServer().getPlayerManager().getPlayerList()) {
            if (!GameFunctions.isPlayerPlayingAndAlive(player)) {
                continue;
            }
            if (!game.canUseKillerFeatures(player) || game.isRole(player, AddonRoles.COUNT)) {
                continue;
            }
            PlayerShopComponent.KEY.get(player).addToBalance(50);
            player.sendMessage(Text.translatable("hud.lansens_roles.count.poison_bonus").formatted(Formatting.GOLD), true);
        }
    }

    public static void clear(ServerWorld world) {
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
        settings.edictTicks = 0;
        broadcastEdict(world);
    }

    private static void broadcastEdict(ServerWorld world) {
        EdictS2CPayload payload = new EdictS2CPayload(AddonWorldSettings.KEY.get(world).edictTicks);
        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
