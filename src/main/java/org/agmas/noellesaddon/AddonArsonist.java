package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameRoundEndComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AddonArsonist {
    public static final int OIL_BARREL_INITIAL_COOLDOWN = 60 * 20;
    public static final int OIL_BARREL_COOLDOWN = 20 * 20;
    public static final int LIGHTER_CHARGE_TICKS = 30 * 20;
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
        if (AddonWorldSettings.KEY.get(player.getWorld()).arsonistKey) {
            player.giveItemStack(new ItemStack(AddonItems.NEUTRAL_KEY));
        }
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!isArsonist(player)) {
                continue;
            }
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.arsonistLighterReady) {
                continue;
            }
            if (state.arsonistLighterChargeTicks > 0) {
                state.arsonistLighterChargeTicks--;
                if (state.arsonistLighterChargeTicks == 0) {
                    state.arsonistLighterReady = true;
                    state.sync();
                    clearDarkFilter(player);
                    player.playSoundToPlayer(SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
                continue;
            }
            if (state.arsonistLighterTriggered || !GameFunctions.isPlayerPlayingAndAlive(player)) {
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
                state.arsonistLighterChargeTicks = LIGHTER_CHARGE_TICKS;
                state.sync();
            }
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
