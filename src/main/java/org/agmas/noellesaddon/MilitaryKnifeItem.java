package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.WatheGameModes;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.record.GameRecordManager;
import net.minecraft.entity.LivingEntity;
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
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

import java.util.List;

public class MilitaryKnifeItem extends Item {
    public static final int STAB_COST = 3;
    public static final int KNOCKBACK_COST = 1;

    public MilitaryKnifeItem(Settings settings) {
        super(settings);
    }

    public static int getUses(ItemStack stack) {
        return stack.getOrDefault(AddonComponents.KNIFE_USES, AddonItems.MILITARY_KNIFE_INITIAL_USES);
    }

    public static void consumeUses(ItemStack stack, int amount, PlayerEntity player) {
        int left = getUses(stack) - amount;
        if (left <= 0) {
            stack.decrement(1);
            if (player instanceof ServerPlayerEntity serverPlayer) {
                serverPlayer.playSoundToPlayer(SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
        } else {
            stack.set(AddonComponents.KNIFE_USES, left);
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (getUses(stack) < STAB_COST) {
            return TypedActionResult.fail(stack);
        }
        user.setCurrentHand(hand);
        user.playSound(WatheSounds.ITEM_KNIFE_PREPARE, 1.0F, 1.0F);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!user.isSpectator() && remainingUseTicks < this.getMaxUseTime(stack, user) - 10
                && user instanceof PlayerEntity attacker && world.isClient && MilitaryKnifeStabHook.stab != null) {
            MilitaryKnifeStabHook.stab.accept(attacker);
        }
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.SPEAR;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 100;
    }

    public static void stab(ServerPlayerEntity player, int targetId) {
        if (player.isSpectator()) {
            return;
        }
        ItemStack stack = player.getMainHandStack();
        if (!(stack.getItem() instanceof MilitaryKnifeItem) || getUses(stack) < STAB_COST) {
            return;
        }
        if (!(player.getServerWorld().getEntityById(targetId) instanceof ServerPlayerEntity target)) {
            return;
        }
        if (target.isSpectator() || target.distanceTo(player) > 3.0) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        GameRecordManager.recordItemUse(player, Registries.ITEM.getId(AddonItems.MILITARY_KNIFE), target, null);
        GameFunctions.killPlayer(target, true, player, GameConstants.DeathReasons.KNIFE);
        target.playSound(WatheSounds.ITEM_KNIFE_STAB, 1.0F, 1.0F);
        player.swingHand(Hand.MAIN_HAND);
        consumeUses(stack, STAB_COST, player);
        if (!player.isCreative() && game.getGameMode() != WatheGameModes.LOOSE_ENDS) {
            int totalPlayers = player.getServerWorld().getPlayers().size();
            int killerCount = game.getAllKillerTeamPlayers().size();
            int killerRatio = game.getKillerDividend();
            int excessPlayers = Math.max(0, totalPlayers - killerCount * killerRatio);
            int baseCooldown = GameConstants.ITEM_COOLDOWNS.get(WatheItems.KNIFE);
            int cooldownReductionPerExcess = GameConstants.getInTicks(0, 5);
            int adjustedCooldown = Math.max(GameConstants.getInTicks(0, 10), baseCooldown - excessPlayers * cooldownReductionPerExcess);
            player.getItemCooldownManager().set(AddonItems.MILITARY_KNIFE, adjustedCooldown);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.lansens_roles.military_knife.tooltip", getUses(stack)).formatted(Formatting.GRAY));
    }
}
