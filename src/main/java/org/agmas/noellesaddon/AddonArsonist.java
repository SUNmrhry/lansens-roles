package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameRoundEndComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AddonArsonist {
    public static final int OIL_BARREL_INITIAL_COOLDOWN = 60 * 20;
    public static final int OIL_BARREL_COOLDOWN = 20 * 20;
    public static final int LIGHTER_WAIT_TICKS = 5 * 20;
    public static final int LIGHTER_COUNTDOWN_TICKS = 80 * 20;
    public static final int HIGHLIGHT_COLOR = 0xFFA500;

    private AddonArsonist() {
    }

    public static boolean isArsonist(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.ARSONIST);
    }

    public static void giveStartingItems(PlayerEntity player) {
        player.giveItemStack(new ItemStack(AddonItems.OIL_BARREL));
        ItemStack lighter = new ItemStack(AddonItems.LIGHTER);
        lighter.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(1));
        player.giveItemStack(lighter);
        player.getItemCooldownManager().set(AddonItems.OIL_BARREL, OIL_BARREL_INITIAL_COOLDOWN);
    }

    public static void tick(MinecraftServer server) {
        for (ServerWorld world : server.getWorlds()) {
            AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
            if (settings.arsonistCountdownTicks <= 0) {
                continue;
            }
            ServerPlayerEntity arsonist = findAliveArsonist(world.getPlayers());
            if (arsonist == null) {
                clearCountdown(world);
                continue;
            }
            settings.arsonistCountdownTicks--;
            if (settings.arsonistCountdownTicks == 0) {
                broadcastCountdown(world);
                AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(arsonist);
                state.arsonistLighterReady = true;
                state.sync();
                clearDarkFilter(arsonist);
                arsonist.playSoundToPlayer(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!isArsonist(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
                continue;
            }
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.arsonistLighterReady) {
                continue;
            }
            if (state.arsonistLighterTriggered) {
                if (state.arsonistLighterChargeTicks > 0) {
                    state.arsonistLighterChargeTicks--;
                    if (state.arsonistLighterChargeTicks == 0) {
                        startCountdown(player.getServerWorld());
                    }
                }
                continue;
            }
            int alive = 0;
            int oiled = 0;
            for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                if (GameFunctions.isPlayerPlayingAndAlive(other)) {
                    alive++;
                    if (state.arsonistOiled.contains(other.getUuid())) {
                        oiled++;
                    }
                }
            }
            if (alive > 0 && oiled * 6 >= alive * 5) {
                state.arsonistLighterTriggered = true;
                state.arsonistLighterChargeTicks = LIGHTER_WAIT_TICKS;
                state.sync();
            }
        }
    }

    private static ServerPlayerEntity findAliveArsonist(List<ServerPlayerEntity> players) {
        for (ServerPlayerEntity player : players) {
            if (isArsonist(player) && GameFunctions.isPlayerPlayingAndAlive(player)) {
                return player;
            }
        }
        return null;
    }

    private static void startCountdown(ServerWorld world) {
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
        settings.arsonistCountdownTicks = LIGHTER_COUNTDOWN_TICKS;
        broadcastCountdown(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 100, 20));
            player.networkHandler.sendPacket(new TitleS2CPacket(
                    Text.translatable("hud.lansens_roles.arsonist.alert.title").withColor(AddonRoles.ARSONIST_COLOR)));
            player.networkHandler.sendPacket(new SubtitleS2CPacket(
                    Text.translatable("hud.lansens_roles.arsonist.alert.subtitle").withColor(0xFFFFFF)));
            player.playSoundToPlayer(AddonSounds.ARSONIST_MOONLIGHT, SoundCategory.MASTER, 1.0F, 1.0F);
        }
    }

    public static void clearCountdown(ServerWorld world) {
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(world);
        settings.arsonistCountdownTicks = 0;
        broadcastCountdown(world);
    }

    private static void broadcastCountdown(ServerWorld world) {
        ArsonistCountdownS2CPayload payload = new ArsonistCountdownS2CPayload(AddonWorldSettings.KEY.get(world).arsonistCountdownTicks);
        for (ServerPlayerEntity player : world.getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void ignite(ServerPlayerEntity arsonist) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(arsonist);
        state.arsonistLighterReady = false;
        state.arsonistLighterChargeTicks = 0;
        state.sync();
        List<UUID> oiled = new ArrayList<>(state.arsonistOiled);
        for (UUID uuid : oiled) {
            ServerPlayerEntity target = arsonist.getServer().getPlayerManager().getPlayer(uuid);
            if (target != null && target != arsonist && GameFunctions.isPlayerPlayingAndAlive(target)) {
                GameFunctions.killPlayer(target, true, arsonist, GameConstants.DeathReasons.GENERIC);
            }
        }
        ServerWorld world = arsonist.getServerWorld();
        GameRoundEndComponent roundEnd = GameRoundEndComponent.KEY.get(world.getScoreboard());
        roundEnd.setRoundEndData(world, List.of(arsonist.getUuid()));
        GameFunctions.stopGame(world);
    }

    private static void clearDarkFilter(ServerPlayerEntity player) {
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(AddonItems.LIGHTER)) {
                stack.remove(DataComponentTypes.CUSTOM_MODEL_DATA);
            }
        }
        for (ItemStack stack : player.getInventory().offHand) {
            if (stack.isOf(AddonItems.LIGHTER)) {
                stack.remove(DataComponentTypes.CUSTOM_MODEL_DATA);
            }
        }
    }
}
