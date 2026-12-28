package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.List;
import java.util.UUID;

public final class AddonAuxiliary {
    public static final int INITIAL_COOLDOWN = 90 * 20;
    public static final int COOLDOWN = 90 * 20;
    public static final int FAIL_COOLDOWN = 15 * 20;

    private AddonAuxiliary() {
    }

    public static boolean isAuxiliary(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.AUXILIARY_POLICE);
    }

    public static void checkRevolver(PlayerEntity player) {
        if (!isAuxiliary(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.auxiliaryRevolverGiven) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        boolean vigilanteDead = false;
        for (UUID uuid : game.getAllWithRole(WatheRoles.VIGILANTE)) {
            if (game.isPlayerDead(uuid)) {
                vigilanteDead = true;
                break;
            }
        }
        if (!vigilanteDead) {
            return;
        }
        player.giveItemStack(new ItemStack(WatheItems.REVOLVER));
        state.auxiliaryRevolverGiven = true;
        state.sync();
    }

    public static void onDeath(ServerPlayerEntity victim) {
        for (ServerPlayerEntity player : victim.getServer().getPlayerManager().getPlayerList()) {
            if (isAuxiliary(player)) {
                checkRevolver(player);
            }
        }
    }

    public static void use(ServerPlayerEntity player) {
        if (!isAuxiliary(player) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.auxiliaryCooldown > 0) {
            return;
        }
        ServerPlayerEntity target = findTarget(player);
        if (target != null && hasRevolver(target)) {
            target.getItemCooldownManager().remove(WatheItems.REVOLVER);
            state.auxiliaryCooldown = COOLDOWN;
            state.sync();
            return;
        }
        if (hasRevolver(player)) {
            player.getItemCooldownManager().remove(WatheItems.REVOLVER);
            state.auxiliaryCooldown = COOLDOWN;
            state.sync();
            return;
        }
        player.sendMessage(Text.translatable("hud.noellesaddon.auxiliary.no_target").formatted(Formatting.RED), true);
        state.auxiliaryCooldown = FAIL_COOLDOWN;
        state.sync();
    }

    private static ServerPlayerEntity findTarget(ServerPlayerEntity player) {
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof ServerPlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 3.0);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof ServerPlayerEntity target) {
            return target;
        }
        return null;
    }

    private static boolean hasRevolver(PlayerEntity player) {
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(WatheItems.REVOLVER)) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offHand) {
            if (stack.isOf(WatheItems.REVOLVER)) {
                return true;
            }
        }
        return false;
    }
}
