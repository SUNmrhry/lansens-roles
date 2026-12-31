package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.api.event.AllowPlayerPunching;
import dev.doctor4t.wathe.api.event.GameEvents;
import dev.doctor4t.wathe.api.event.KillPlayer;
import dev.doctor4t.wathe.api.event.RoleAssigned;
import dev.doctor4t.wathe.api.event.ShopPurchase;
import dev.doctor4t.wathe.api.event.TaskComplete;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.silencer.SilencedPlayerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class AddonAbilities {
    public static final Identifier JESTER_ID = Identifier.of("noellesroles", "jester");

    public static void register() {
        RoleAssigned.EVENT.register((player, role) -> {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            state.reset();
            if (role == AddonRoles.LIEUTENANT) {
                state.set(true, false, false);
                player.giveItemStack(new ItemStack(AddonItems.MILITARY_REVOLVER));
                player.getItemCooldownManager().set(AddonItems.MILITARY_REVOLVER, AddonItems.MILITARY_REVOLVER_INITIAL_COOLDOWN);
            } else if (role != null && role.identifier().equals(JESTER_ID)) {
                if (AddonWorldSettings.KEY.get(player.getWorld()).jester) {
                    player.giveItemStack(new ItemStack(AddonItems.FAKE_KNIFE));
                    player.giveItemStack(new ItemStack(AddonItems.FAKE_REVOLVER));
                }
            } else if (role != null && role.identifier().equals(AddonAttendant.ROLE_ID)) {
                if (AddonWorldSettings.KEY.get(player.getWorld()).attendant) {
                    state.attendantCooldown = AddonAttendant.INITIAL_COOLDOWN;
                    state.sync();
                }
            } else if (role == AddonRoles.ATHLETE) {
                state.athleteCooldown = AddonAthlete.INITIAL_COOLDOWN;
                state.sync();
            } else if (role == AddonRoles.ARSONIST) {
                AddonArsonist.giveStartingItems(player);
            } else if (role == AddonRoles.AUXILIARY_POLICE) {
                state.auxiliaryCooldown = AddonAuxiliary.INITIAL_COOLDOWN;
                state.sync();
                AddonAuxiliary.checkRevolver(player);
            } else if (role == AddonRoles.COUNT) {
                state.countCooldown = AddonCount.INITIAL_COOLDOWN;
                state.sync();
            } else if (role == AddonRoles.SCHRODINGER_CAT) {
                state.schrodingerShield = true;
                state.sync();
            } else if (role == AddonRoles.ROBOT) {
                state.robotShield = true;
                player.setSprinting(false);
                state.sync();
            } else if (role == AddonRoles.SECURITY_GUARD && player instanceof ServerPlayerEntity serverPlayer) {
                AddonSecurityGuard.giveStartingItems(serverPlayer);
            }
        });

        GameEvents.ON_FINISH_INITIALIZE.register((world, game) -> {
            if (world instanceof ServerWorld serverWorld) {
                AddonCount.clear(serverWorld);
                AddonArsonist.clearCountdown(serverWorld);
                AddonSecurityGuard.clearDrones(serverWorld);
                AddonWorldSettings settings = AddonWorldSettings.KEY.get(serverWorld);
                settings.startPlayerCount = game.getAllPlayers().size();
                for (ServerPlayerEntity player : serverWorld.getPlayers()) {
                    if (game.isRole(player, AddonRoles.ROBOT)) {
                        player.setSprinting(false);
                    }
                    if (game.isRole(player, AddonRoles.PREACHER)) {
                        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
                        state.purifyCooldown = AddonPreacher.INITIAL_COOLDOWN;
                        state.sync();
                    } else if (game.isRole(player, WatheRoles.VIGILANTE)) {
                        player.getItemCooldownManager().set(WatheItems.REVOLVER, 5 * 20);
                    } else if (game.isRole(player, Noellesroles.SILENCER)) {
                        if (settings.silencer) {
                            AbilityPlayerComponent.KEY.get(player).setCooldown(AddonRoleAbilities.SILENCER_COOLDOWN);
                        }
                    } else if (game.isRole(player, Noellesroles.PARTY_ANIMAL)) {
                        if (settings.partyAnimal) {
                            AbilityPlayerComponent.KEY.get(player).setCooldown(AddonRoleAbilities.PARTY_ANIMAL_COOLDOWN);
                        }
                    }
                }
            }
        });

        AllowPlayerPunching.EVENT.register((attacker, victim) -> {
            if (!attacker.getMainHandStack().isOf(AddonItems.MILITARY_KNIFE)) {
                return false;
            }
            if (attacker != victim && attacker instanceof ServerPlayerEntity) {
                MilitaryKnifeItem.consumeUses(attacker.getMainHandStack(), MilitaryKnifeItem.KNOCKBACK_COST, attacker);
            }
            return true;
        });

        KillPlayer.BEFORE.register((victim, killer, deathReason) -> {
            AddonAbilityStateComponent victimState = AddonAbilityStateComponent.KEY.get(victim);
            if (victimState.holyTicks > 0) {
                victimState.holyAbsorbed = true;
                victimState.sync();
                return KillPlayer.KillResult.cancel();
            }
            if (victimState.robotShield && AddonRobot.isRobot(victim)) {
                victimState.robotShield = false;
                victimState.sync();
                return KillPlayer.KillResult.cancel();
            }
            KillPlayer.KillResult catResult = AddonSchrodingerCat.onKill(victim, killer, deathReason);
            if (catResult != null) {
                return catResult;
            }
            if (killer == null || killer == victim) {
                return null;
            }
            GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
            if (!game.isRole(killer, AddonRoles.LIEUTENANT) || game.isPlayerDead(victim.getUuid())) {
                return null;
            }
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(killer);
            if (!state.available || !state.enabled || state.used) {
                return null;
            }
            state.set(true, false, true);
            game.addRole(victim, AddonRoles.SOLDIER);
            AddonAbilityStateComponent.KEY.get(victim).reset();
            PlayerInventory inventory = victim.getInventory();
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.getStack(i);
                if (!stack.isEmpty() && GameFunctions.shouldDropOnDeath(stack, victim)) {
                    victim.dropItem(stack.copy(), true, false);
                }
            }
            inventory.clear();
            return KillPlayer.KillResult.cancel();
        });

        KillPlayer.AFTER.register((victim, killer, deathReason) -> {
            AddonProphet.onKill(victim, killer);
            AddonAuxiliary.onDeath(victim);
            AddonCount.onDeath(victim, deathReason);
            AddonSecurityGuard.onDeath(victim);
            GameWorldComponent game = GameWorldComponent.KEY.get(victim.getWorld());
            if (killer != null && killer != victim) {
                AddonAgent.onKnifeKill(victim, killer, deathReason);
            }
            if (killer != null && killer != victim && game.isRole(killer, AddonRoles.LIEUTENANT)) {
                PlayerShopComponent.KEY.get(killer).addToBalance(100);
            }
            if (!game.isRole(victim, AddonRoles.LIEUTENANT)) {
                return;
            }
            for (ServerPlayerEntity player : victim.getServer().getPlayerManager().getPlayerList()) {
                if (!game.isRole(player, AddonRoles.SOLDIER) || game.isPlayerDead(player.getUuid())) {
                    continue;
                }
                promote(game, player);
            }
        });

        ShopPurchase.AFTER.register((player, entry, index, pricePaid) -> AddonAgent.onShopPurchase(player, entry));

        TaskComplete.EVENT.register((player, taskType) -> {
            GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
            if (game.isRole(player, AddonRoles.SOLDIER) || game.isRole(player, AddonRoles.PREACHER)
                    || game.isRole(player, AddonRoles.ARSONIST) || game.isRole(player, AddonRoles.ATHLETE)) {
                PlayerShopComponent.KEY.get(player).addToBalance(50);
            } else if (isAttendant(game, player) && AddonWorldSettings.KEY.get(player.getWorld()).attendant) {
                PlayerShopComponent.KEY.get(player).addToBalance(50);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
                if (state.attendantCooldown > 0) {
                    state.attendantCooldown--;
                    if (state.attendantCooldown % 20 == 0) {
                        state.sync();
                    }
                }
                if (state.athleteCooldown > 0) {
                    state.athleteCooldown--;
                    if (state.athleteCooldown % 20 == 0) {
                        state.sync();
                    }
                }
                if (state.auxiliaryCooldown > 0) {
                    state.auxiliaryCooldown--;
                    if (state.auxiliaryCooldown % 20 == 0) {
                        state.sync();
                    }
                }
                int silenceTicks = SilencedPlayerComponent.KEY.get(player).getSilenceTicks();
                if (state.silencedTicks != silenceTicks) {
                    state.silencedTicks = silenceTicks;
                    if (silenceTicks <= 0 || silenceTicks % 20 == 0) {
                        state.sync();
                    }
                }
                if (player.getWorld() instanceof ServerWorld world && world.getTime() % 200L == 0L) {
                    GameWorldComponent game = GameWorldComponent.KEY.get(world);
                    if (game.isRole(player, AddonRoles.LIEUTENANT) && GameFunctions.isPlayerPlayingAndAlive(player)) {
                        PlayerShopComponent.KEY.get(player).addToBalance(5);
                    }
                }
            }
            AddonPreacher.tick(server);
            AddonProphet.tick(server);
            AddonAthlete.tick(server);
            AddonArsonist.tick(server);
            AddonCount.tick(server);
            AddonRobot.tick(server);
            AddonSecurityGuard.tick(server);
        });

        GameEvents.ON_FINISH_FINALIZE.register((world, game) -> {
            if (world instanceof ServerWorld serverWorld) {
                AddonCount.clear(serverWorld);
                AddonArsonist.clearCountdown(serverWorld);
                AddonSecurityGuard.clearDrones(serverWorld);
                for (ServerPlayerEntity player : serverWorld.getPlayers()) {
                    AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
                    if (state.athleteCarried != null) {
                        ServerPlayerEntity carried = serverWorld.getServer().getPlayerManager().getPlayer(state.athleteCarried);
                        if (carried != null && carried.getVehicle() == player) {
                            carried.stopRiding();
                        }
                    }
                    state.reset();
                }
            }
        });
    }

    public static void toggle(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (game.isRole(player, AddonRoles.ATHLETE) && player instanceof ServerPlayerEntity serverPlayer) {
            AddonAthlete.use(serverPlayer);
            return;
        }
        if (game.isRole(player, AddonRoles.AUXILIARY_POLICE) && player instanceof ServerPlayerEntity serverPlayer) {
            AddonAuxiliary.use(serverPlayer);
            return;
        }
        if (game.isRole(player, AddonRoles.COUNT) && player instanceof ServerPlayerEntity serverPlayer) {
            AddonCount.use(serverPlayer);
            return;
        }
        if (game.isRole(player, AddonRoles.SECURITY_GUARD) && player instanceof ServerPlayerEntity serverPlayer) {
            AddonSecurityGuard.use(serverPlayer);
            return;
        }
        if (!game.isRole(player, AddonRoles.LIEUTENANT)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.available || state.used) {
            return;
        }
        state.set(true, !state.enabled, state.used);
    }

    private static void promote(GameWorldComponent game, ServerPlayerEntity player) {
        game.addRole(player, AddonRoles.LIEUTENANT);
        player.giveItemStack(new ItemStack(AddonItems.MILITARY_REVOLVER));
        AddonAbilityStateComponent.KEY.get(player).set(false, false, true);
    }

    private static boolean isAttendant(GameWorldComponent game, PlayerEntity player) {
        Role role = game.getRole(player);
        return role != null && role.identifier().equals(AddonAttendant.ROLE_ID);
    }
}
