package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.record.GameRecordManager;
import dev.doctor4t.wathe.util.ShootMuzzleS2CPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class MilitaryRevolverItem extends Item {
    public MilitaryRevolverItem(Settings settings) {
        super(settings);
    }

    public static int getUses(ItemStack stack) {
        return stack.getOrDefault(AddonComponents.REVOLVER_USES, AddonItems.MILITARY_REVOLVER_INITIAL_USES);
    }

    public static void consumeUses(ItemStack stack, PlayerEntity player) {
        int left = getUses(stack) - 1;
        if (left <= 0) {
            stack.decrement(1);
            if (player instanceof ServerPlayerEntity serverPlayer) {
                serverPlayer.playSoundToPlayer(SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        } else {
            stack.set(AddonComponents.REVOLVER_USES, left);
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient && MilitaryRevolverShootHook.shoot != null) {
            MilitaryRevolverShootHook.shoot.accept(user);
        }
        return TypedActionResult.consume(user.getStackInHand(hand));
    }

    public static void shoot(ServerPlayerEntity player, int targetId) {
        if (player.isSpectator()) {
            return;
        }
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof MilitaryRevolverItem)) {
            return;
        }
        if (getUses(stack) <= 0) {
            return;
        }
        if (player.getItemCooldownManager().isCoolingDown(AddonItems.MILITARY_REVOLVER)) {
            return;
        }
        player.getWorld().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                WatheSounds.ITEM_REVOLVER_CLICK, SoundCategory.PLAYERS, 0.5F, 1.0F + player.getRandom().nextFloat() * 0.1F - 0.05F);
        ServerPlayerEntity target = null;
        if (player.getServerWorld().getEntityById(targetId) instanceof ServerPlayerEntity candidate
                && !candidate.isSpectator() && candidate.distanceTo(player) < 65.0) {
            target = candidate;
        }
        GameRecordManager.recordItemUse(player, Registries.ITEM.getId(AddonItems.MILITARY_REVOLVER), target, null);
        if (target != null) {
            GameFunctions.killPlayer(target, true, player, GameConstants.DeathReasons.GUN);
        }
        player.getWorld().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                WatheSounds.ITEM_REVOLVER_SHOOT, SoundCategory.PLAYERS, 5.0F, 1.0F + player.getRandom().nextFloat() * 0.1F - 0.05F);
        for (ServerPlayerEntity tracking : PlayerLookup.tracking(player)) {
            ServerPlayNetworking.send(tracking, new ShootMuzzleS2CPayload(player.getUuidAsString()));
        }
        ServerPlayNetworking.send(player, new ShootMuzzleS2CPayload(player.getUuidAsString()));
        consumeUses(stack, player);
        if (!player.isCreative()) {
            player.getItemCooldownManager().set(AddonItems.MILITARY_REVOLVER, AddonItems.MILITARY_REVOLVER_COOLDOWN);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.lansens_roles.military_revolver.tooltip", getUses(stack)).formatted(Formatting.GRAY));
    }
}
