package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheSounds;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;

public final class AddonNetworking {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(AbilityTogglePayload.ID, AbilityTogglePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AbilityTogglePayload.ID, (payload, context) -> AddonAbilities.toggle(context.player()));

        PayloadTypeRegistry.playC2S().register(FakeGunShootPayload.ID, FakeGunShootPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(FakeGunShootPayload.ID, (payload, context) -> shootFakeGun(context.player()));

        PayloadTypeRegistry.playC2S().register(ConductorInspectPayload.ID, ConductorInspectPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConductorInspectPayload.ID, (payload, context) -> AddonConductor.inspect(context.player(), payload.targetId()));

        PayloadTypeRegistry.playS2C().register(ConductorInspectS2CPayload.ID, ConductorInspectS2CPayload.CODEC);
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
