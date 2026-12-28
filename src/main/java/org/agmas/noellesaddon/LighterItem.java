package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class LighterItem extends Item {
    public LighterItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }
        if (!(user instanceof ServerPlayerEntity player) || !AddonArsonist.isArsonist(player)) {
            return TypedActionResult.fail(stack);
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.arsonistLighterReady) {
            return TypedActionResult.fail(stack);
        }
        world.playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 1.0F, 1.0F);
        for (ServerPlayerEntity other : player.getServer().getPlayerManager().getPlayerList()) {
            other.playSoundToPlayer(SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        AddonArsonist.ignite(player);
        return TypedActionResult.consume(stack);
    }
}
