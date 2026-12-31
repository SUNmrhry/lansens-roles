package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheSounds;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.World;

public final class AddonNetworking {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(AbilityTogglePayload.ID, AbilityTogglePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityTogglePayload.ID, (payload, context) -> AddonAbilities.toggle(context.player()));

        PayloadTypeRegistry.playC2S().register(FakeGunShootPayload.ID, FakeGunShootPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(FakeGunShootPayload.ID, (payload, context) -> shootFakeGun(context.player()));

        PayloadTypeRegistry.playC2S().register(AttendantInspectPayload.ID, AttendantInspectPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AttendantInspectPayload.ID, (payload, context) -> AddonAttendant.inspect(context.player(), payload.targetId()));

        PayloadTypeRegistry.playC2S().register(PathogenSelfInfectPayload.ID, PathogenSelfInfectPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PathogenSelfInfectPayload.ID, (payload, context) -> NoellesRolesCompat.useAbility(context.player()));

        PayloadTypeRegistry.playC2S().register(PurifyPayload.ID, PurifyPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PurifyPayload.ID, (payload, context) -> AddonPreacher.start(context.player(), payload.targetId()));

        PayloadTypeRegistry.playC2S().register(ProphetUsePayload.ID, ProphetUsePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ProphetUsePayload.ID, (payload, context) -> AddonProphet.use(context.player(), payload.targetUuid()));

        PayloadTypeRegistry.playC2S().register(AbilityTargetPayload.ID, AbilityTargetPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityTargetPayload.ID, (payload, context) -> AddonRoleAbilities.onTarget(context.player(), payload.targetUuid()));

        PayloadTypeRegistry.playC2S().register(MilitaryKnifeStabPayload.ID, MilitaryKnifeStabPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MilitaryKnifeStabPayload.ID, (payload, context) -> MilitaryKnifeItem.stab(context.player(), payload.targetId()));

        PayloadTypeRegistry.playC2S().register(MilitaryRevolverShootPayload.ID, MilitaryRevolverShootPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MilitaryRevolverShootPayload.ID, (payload, context) -> MilitaryRevolverItem.shoot(context.player(), payload.targetId()));

        PayloadTypeRegistry.playC2S().register(DroneControlPayload.ID, DroneControlPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DroneControlPayload.ID, (payload, context) -> AddonSecurityGuard.handleControl(context.player(), payload));

        PayloadTypeRegistry.playC2S().register(DroneDoorPayload.ID, DroneDoorPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DroneDoorPayload.ID, (payload, context) -> AddonSecurityGuard.openDoor(context.player(), payload.x(), payload.y(), payload.z()));

        PayloadTypeRegistry.playS2C().register(AttendantInspectS2CPayload.ID, AttendantInspectS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WorldSettingsS2CPayload.ID, WorldSettingsS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AbilitySuccessS2CPayload.ID, AbilitySuccessS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ProphetDeathS2CPayload.ID, ProphetDeathS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EdictS2CPayload.ID, EdictS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ArsonistCountdownS2CPayload.ID, ArsonistCountdownS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CenterMessageS2CPayload.ID, CenterMessageS2CPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendSettings(handler.player));
    }

    public static void sendSettings(ServerPlayerEntity player) {
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(player.getWorld());
        ServerPlayNetworking.send(player, new WorldSettingsS2CPayload(settings.jester, settings.pathogen, settings.attendant, settings.partyAnimal, settings.silencer, settings.prophet));
    }

    public static void broadcastSettings(World world) {
        if (world instanceof ServerWorld serverWorld) {
            AddonWorldSettings settings = AddonWorldSettings.KEY.get(serverWorld);
            WorldSettingsS2CPayload payload = new WorldSettingsS2CPayload(settings.jester, settings.pathogen, settings.attendant, settings.partyAnimal, settings.silencer, settings.prophet);
            for (ServerPlayerEntity player : serverWorld.getPlayers()) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    private static void shootFakeGun(ServerPlayerEntity player) {
        if (player.isSpectator()) {
            return;
        }
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof FakeRevolverItem)) {
            return;
        }
        if (player.getItemCooldownManager().isCoolingDown(stack.getItem())) {
            return;
        }
        player.getWorld().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                WatheSounds.ITEM_REVOLVER_CLICK, SoundCategory.PLAYERS, 0.5F, 1.0F + player.getRandom().nextFloat() * 0.1F - 0.05F);
        player.getWorld().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                WatheSounds.ITEM_REVOLVER_SHOOT, SoundCategory.PLAYERS, 5.0F, 1.0F + player.getRandom().nextFloat() * 0.1F - 0.05F);
        if (!player.isCreative()) {
            player.getItemCooldownManager().set(stack.getItem(), GameConstants.ITEM_COOLDOWNS.getOrDefault(stack.getItem(), 0));
        }
    }
}
