package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.agmas.noellesaddon.mixin.ItemCooldownEntryAccessor;
import org.agmas.noellesaddon.mixin.ItemCooldownManagerAccessor;
import org.agmas.noellesaddon.mixin.PlayerShopComponentAccessor;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.partyanimal.PartyAnimalPlayerComponent;
import org.agmas.noellesroles.silencer.SilencedPlayerComponent;
import org.agmas.noellesroles.taotie.SwallowedPlayerComponent;
import org.agmas.noellesroles.voice.HeliumBuzzPlayerComponent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class AddonRoleAbilities {
    public static final int SILENCER_COOLDOWN = 30 * 20;
    public static final int PARTY_ANIMAL_COOLDOWN = 20 * 20;
    private static final int BUZZ_TICKS = GameConstants.getInTicks(7, 30);
    private static final int FRENZY_REDUCTION_TICKS = 40 * 20;

    public static void onTarget(ServerPlayerEntity player, UUID targetUuid) {
        if (player.getServer() == null) {
            return;
        }
        ServerPlayerEntity target = player.getServer().getPlayerManager().getPlayer(targetUuid);
        if (target == null) {
            return;
        }
        if (target == player) {
            if (NoellesRolesCompat.isPartyAnimal(player)) {
                selfBuzz(player);
            }
            return;
        }
        if (NoellesRolesCompat.isSilencer(player)) {
            silence(player, target);
        } else if (NoellesRolesCompat.isPartyAnimal(player)) {
            buzz(player, target);
        }
    }

    private static void selfBuzz(ServerPlayerEntity player) {
        if (!canAct(player, AddonWorldSettings.KEY.get(player.getWorld()).partyAnimal)) {
            return;
        }
        HeliumBuzzPlayerComponent buzz = HeliumBuzzPlayerComponent.KEY.get(player);
        int currentLevel = buzz.isActive() ? buzz.getAmplifier() + 1 : 0;
        if (currentLevel >= 3) {
            player.sendMessage(Text.translatable("tip.partyanimal.maxed", player.getDisplayName()).formatted(Formatting.GREEN), true);
            return;
        }
        int newLevel = currentLevel + 1;
        buzz.apply(BUZZ_TICKS, newLevel - 1);
        AbilityPlayerComponent.KEY.get(player).setCooldown(PARTY_ANIMAL_COOLDOWN);
        player.sendMessage(Text.translatable("tip.partyanimal.self", newLevel).formatted(Formatting.GREEN), true);
        ServerPlayNetworking.send(player, new AbilitySuccessS2CPayload(true, player.getDisplayName().getString()));
        if (newLevel == 3) {
            partyFrenzy(player);
        }
    }

    private static void silence(ServerPlayerEntity player, ServerPlayerEntity target) {
        if (!canAct(player, AddonWorldSettings.KEY.get(player.getWorld()).silencer)) {
            return;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(target) || SwallowedPlayerComponent.isPlayerSwallowed(target)) {
            return;
        }
        SilencedPlayerComponent silenced = SilencedPlayerComponent.KEY.get(target);
        if (silenced.isSilenced()) {
            return;
        }
        silenced.applySilence(player.getUuid());
        AbilityPlayerComponent.KEY.get(player).setCooldown(SILENCER_COOLDOWN);
        player.sendMessage(Text.translatable("tip.silencer.success", target.getDisplayName()).formatted(Formatting.DARK_GRAY), true);
        ServerPlayNetworking.send(player, new AbilitySuccessS2CPayload(false, target.getDisplayName().getString()));
    }

    private static void buzz(ServerPlayerEntity player, ServerPlayerEntity target) {
        if (!canAct(player, AddonWorldSettings.KEY.get(player.getWorld()).partyAnimal)) {
            return;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(target) || SwallowedPlayerComponent.isPlayerSwallowed(target)) {
            return;
        }
        HeliumBuzzPlayerComponent buzz = HeliumBuzzPlayerComponent.KEY.get(target);
        int currentLevel = buzz.isActive() ? buzz.getAmplifier() + 1 : 0;
        if (currentLevel >= 3) {
            player.sendMessage(Text.translatable("tip.partyanimal.maxed", target.getDisplayName()).formatted(Formatting.GREEN), true);
            return;
        }
        PartyAnimalPlayerComponent party = PartyAnimalPlayerComponent.KEY.get(player);
        if (target.getUuid().equals(party.getLastReleasedTargetUuid())) {
            player.sendMessage(Text.translatable("tip.partyanimal.repeat_blocked", target.getDisplayName()).formatted(Formatting.GREEN), true);
            return;
        }
        int newLevel = currentLevel + 1;
        buzz.apply(BUZZ_TICKS, newLevel - 1);
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        int reward = 0;
        if (!game.canUseKillerFeatures(target)
                && !game.isRole(target, Noellesroles.UNDERCOVER)
                && party.getRewardedLevel(target.getUuid()) < newLevel) {
            reward = switch (newLevel) {
                case 1 -> 50;
                case 2 -> 75;
                default -> 100;
            };
            PlayerShopComponent.KEY.get(player).addToBalance(reward);
            party.recordRewarded(target.getUuid(), newLevel);
        }
        AbilityPlayerComponent.KEY.get(player).setCooldown(PARTY_ANIMAL_COOLDOWN);
        party.setLastReleasedTargetUuid(target.getUuid());
        Text msg = reward > 0
                ? Text.translatable("tip.partyanimal.success", target.getDisplayName(), newLevel, reward)
                : Text.translatable("tip.partyanimal.success_no_reward", target.getDisplayName(), newLevel);
        player.sendMessage(msg.copy().formatted(Formatting.GREEN), true);
        ServerPlayNetworking.send(player, new AbilitySuccessS2CPayload(true, target.getDisplayName().getString()));
        if (newLevel == 3) {
            partyFrenzy(player);
        }
    }

    private static boolean canAct(ServerPlayerEntity player, boolean enabled) {
        if (!enabled) {
            return false;
        }
        if (!GameFunctions.isPlayerPlayingAndAlive(player) || SwallowedPlayerComponent.isPlayerSwallowed(player)) {
            return false;
        }
        return AbilityPlayerComponent.KEY.get(player).getCooldown() <= 0;
    }

    private static void partyFrenzy(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        for (ServerPlayerEntity other : world.getPlayers()) {
            other.playSoundToPlayer(SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, SoundCategory.PLAYERS, 1.0F, 1.0F);
            other.playSoundToPlayer(SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        reduceItemCooldowns(player, FRENZY_REDUCTION_TICKS);
        reduceShopCooldowns(player, FRENZY_REDUCTION_TICKS);
    }

    private static void reduceItemCooldowns(PlayerEntity player, int ticks) {
        ItemCooldownManager manager = player.getItemCooldownManager();
        ItemCooldownManagerAccessor accessor = (ItemCooldownManagerAccessor) manager;
        int now = accessor.getTick();
        Map<Item, Integer> remaining = new HashMap<>();
        for (Map.Entry<Item, ?> entry : accessor.getEntries().entrySet()) {
            int left = ((ItemCooldownEntryAccessor) entry.getValue()).getEndTick() - now;
            if (left > 0) {
                remaining.put(entry.getKey(), left);
            }
        }
        for (Map.Entry<Item, Integer> entry : remaining.entrySet()) {
            int left = entry.getValue() - ticks;
            if (left <= 0) {
                manager.remove(entry.getKey());
            } else {
                manager.set(entry.getKey(), left);
            }
        }
    }

    private static void reduceShopCooldowns(PlayerEntity player, int ticks) {
        PlayerShopComponent shop = PlayerShopComponent.KEY.get(player);
        Map<String, Integer> cooldowns = ((PlayerShopComponentAccessor) shop).getCooldowns();
        Iterator<Map.Entry<String, Integer>> iterator = cooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            int left = entry.getValue() - ticks;
            if (left <= 0) {
                iterator.remove();
            } else {
                entry.setValue(left);
            }
        }
        shop.sync();
    }
}
