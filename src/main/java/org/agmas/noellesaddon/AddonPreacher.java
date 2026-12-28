package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class AddonPreacher {
    public static final Identifier ROLE_ID = Identifier.of("lansens_roles", "preacher");
    public static final int CHANNEL_TICKS = 100;
    public static final int INITIAL_COOLDOWN = 60 * 20;
    public static final int SUCCESS_COOLDOWN = 150 * 20;
    public static final int CANCEL_COOLDOWN = 15 * 20;
    public static final int COST = 150;
    public static final int HOLY_TICKS = 20 * 20;

    private static final Map<UUID, Channel> CHANNELS = new HashMap<>();

    private static final class Channel {
        final UUID target;
        final double casterX;
        final double casterY;
        final double casterZ;
        final double targetX;
        final double targetY;
        final double targetZ;
        int ticksLeft;

        Channel(UUID target, double casterX, double casterY, double casterZ,
                double targetX, double targetY, double targetZ, int ticksLeft) {
            this.target = target;
            this.casterX = casterX;
            this.casterY = casterY;
            this.casterZ = casterZ;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.ticksLeft = ticksLeft;
        }
    }

    public static void start(ServerPlayerEntity caster, int targetId) {
        GameWorldComponent game = GameWorldComponent.KEY.get(caster.getWorld());
        if (!game.isRole(caster, AddonRoles.PREACHER) || !GameFunctions.isPlayerPlayingAndAlive(caster)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(caster);
        if (state.purifyCooldown > 0 || state.purifyTicks > 0 || CHANNELS.containsKey(caster.getUuid())) {
            return;
        }
        Entity entity = caster.getWorld().getEntityById(targetId);
        if (!(entity instanceof ServerPlayerEntity target) || target == caster || !GameFunctions.isPlayerPlayingAndAlive(target)) {
            return;
        }
        if (caster.squaredDistanceTo(target) > 16.0) {
            return;
        }
        if (PlayerShopComponent.KEY.get(caster).getBalance() < COST) {
            return;
        }
        state.purifyTicks = CHANNEL_TICKS;
        state.sync();
        CHANNELS.put(caster.getUuid(), new Channel(target.getUuid(), caster.getX(), caster.getY(), caster.getZ(),
                target.getX(), target.getY(), target.getZ(), CHANNEL_TICKS));
    }

    public static void tick(MinecraftServer server) {
        if (!CHANNELS.isEmpty()) {
            Iterator<Map.Entry<UUID, Channel>> iterator = CHANNELS.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, Channel> entry = iterator.next();
                ServerPlayerEntity caster = server.getPlayerManager().getPlayer(entry.getKey());
                Channel channel = entry.getValue();
                ServerPlayerEntity target = server.getPlayerManager().getPlayer(channel.target);
                if (caster == null || target == null
                        || !GameFunctions.isPlayerPlayingAndAlive(caster)
                        || !GameFunctions.isPlayerPlayingAndAlive(target)
                        || moved(caster, channel.casterX, channel.casterY, channel.casterZ)
                        || moved(target, channel.targetX, channel.targetY, channel.targetZ)) {
                    iterator.remove();
                    if (caster != null) {
                        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(caster);
                        if (state.purifyTicks > 0) {
                            state.purifyTicks = 0;
                            state.purifyCooldown = CANCEL_COOLDOWN;
                            state.sync();
                        }
                    }
                    continue;
                }
                channel.ticksLeft--;
                AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(caster);
                state.purifyTicks = Math.max(0, channel.ticksLeft);
                state.sync();
                if (channel.ticksLeft <= 0) {
                    iterator.remove();
                    state.purifyCooldown = SUCCESS_COOLDOWN;
                    state.sync();
                    PlayerShopComponent.KEY.get(caster).addToBalance(-COST);
                    target.getWorld().playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    AddonAbilityStateComponent targetState = AddonAbilityStateComponent.KEY.get(target);
                    targetState.holyTicks = HOLY_TICKS;
                    targetState.holyAbsorbed = false;
                    targetState.sync();
                }
            }
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.purifyCooldown > 0) {
                state.purifyCooldown--;
                if (state.purifyCooldown % 20 == 0) {
                    state.sync();
                }
            }
            if (state.holyTicks > 0) {
                state.holyTicks--;
                boolean expired = state.holyTicks == 0;
                if (state.holyTicks % 20 == 0 || expired) {
                    state.sync();
                }
                if (expired && state.holyAbsorbed) {
                    state.holyAbsorbed = false;
                    state.sync();
                    GameFunctions.killPlayer(player, true, null);
                }
            }
        }
    }

    private static boolean moved(PlayerEntity player, double x, double y, double z) {
        return player.squaredDistanceTo(x, y, z) > 0.0001;
    }
}
