package org.agmas.noellesaddon;

import dev.caecorthus.sparktraits.api.SparkTraitsApi;
import dev.caecorthus.sparktraits.api.TraitDefinition;
import dev.caecorthus.sparktraits.api.TraitRegistry;
import dev.caecorthus.sparktraits.component.TraitWorldComponent;
import dev.doctor4t.wathe.api.Faction;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.GameEvents;
import dev.doctor4t.wathe.api.event.KillPlayer;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AddonLover {
    public static final Identifier LOVER_ID = NoellesAddon.id("lover");
    private static final float APPEAR_CHANCE = 0.25F;
    private static final Map<UUID, UUID> PARTNERS = new HashMap<>();

    public static void register() {
        TraitRegistry.register(TraitDefinition.builder(LOVER_ID, 0xFF69B4).weight(0).uniquePerGame().build());
        GameEvents.ON_FINISH_INITIALIZE.register(AddonLover::onFinishInitialize);
        GameEvents.ON_FINISH_FINALIZE.register((world, game) -> PARTNERS.clear());
        KillPlayer.AFTER.register(AddonLover::onKillPlayer);
    }

    public static UUID getPartner(UUID uuid) {
        return PARTNERS.get(uuid);
    }

    private static void onFinishInitialize(World world, GameWorldComponent game) {
        PARTNERS.clear();
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(serverWorld);
        if (settings.loverThreshold <= 0 || game.getAllPlayers().size() < settings.loverThreshold) {
            return;
        }
        if (serverWorld.getRandom().nextFloat() >= APPEAR_CHANCE) {
            return;
        }
        List<ServerPlayerEntity> players = new ArrayList<>();
        for (UUID uuid : game.getAllPlayers()) {
            ServerPlayerEntity player = serverWorld.getServer().getPlayerManager().getPlayer(uuid);
            if (player != null) {
                players.add(player);
            }
        }
        List<int[]> pairs = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            for (int j = i + 1; j < players.size(); j++) {
                if (canPair(game.getRole(players.get(i)), game.getRole(players.get(j)))) {
                    pairs.add(new int[]{i, j});
                }
            }
        }
        if (pairs.isEmpty()) {
            return;
        }
        int[] chosen = pairs.get(serverWorld.getRandom().nextInt(pairs.size()));
        ServerPlayerEntity first = players.get(chosen[0]);
        ServerPlayerEntity second = players.get(chosen[1]);
        PARTNERS.put(first.getUuid(), second.getUuid());
        PARTNERS.put(second.getUuid(), first.getUuid());
        TraitWorldComponent traitWorld = TraitWorldComponent.KEY.get(serverWorld);
        traitWorld.markUniqueTraitUsed(LOVER_ID);
        giveLover(first, second, traitWorld);
        giveLover(second, first, traitWorld);
    }

    private static boolean canPair(Role first, Role second) {
        if (first == null || second == null) {
            return false;
        }
        Faction a = first.getFaction();
        Faction b = second.getFaction();
        if (a == Faction.NONE || b == Faction.NONE) {
            return false;
        }
        if (a == Faction.CIVILIAN && b == Faction.KILLER || a == Faction.KILLER && b == Faction.CIVILIAN) {
            return false;
        }
        if (a == Faction.NEUTRAL && b == Faction.NEUTRAL) {
            return false;
        }
        return !(a == Faction.KILLER && b == Faction.KILLER);
    }

    private static void giveLover(ServerPlayerEntity player, ServerPlayerEntity partner, TraitWorldComponent traitWorld) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        state.loverPartner = partner.getUuid();
        state.sync();
        List<Identifier> active = new ArrayList<>(SparkTraitsApi.getActiveTraitIds(player));
        if (!active.contains(LOVER_ID)) {
            active.add(LOVER_ID);
        }
        Set<Identifier> revealed = new LinkedHashSet<>(SparkTraitsApi.getRevealedTraitIds(player));
        revealed.add(LOVER_ID);
        SparkTraitsApi.restoreActiveTraitsForRuntime(player, active, revealed);
        traitWorld.snapshotRoundTraits(player.getUuid(), active);
    }

    private static void onKillPlayer(ServerPlayerEntity victim, ServerPlayerEntity killer, Identifier deathReason) {
        UUID partnerUuid = PARTNERS.get(victim.getUuid());
        if (partnerUuid == null || victim.getServer() == null) {
            return;
        }
        ServerPlayerEntity partner = victim.getServer().getPlayerManager().getPlayer(partnerUuid);
        if (partner == null || partner == victim || !GameFunctions.isPlayerPlayingAndAlive(partner)) {
            return;
        }
        GameFunctions.killPlayer(partner, true, null, LOVER_ID, true);
    }
}
