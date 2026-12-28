package org.agmas.noellesaddon;

import dev.doctor4t.wathe.block.SmallDoorBlock;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class MilitaryLockpickItem extends Item implements AdventureUsable {
    public MilitaryLockpickItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof SmallDoorBlock)) {
            return super.useOnBlock(context);
        }
        BlockPos lowerPos = state.get(SmallDoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        if (!(world.getBlockEntity(lowerPos) instanceof SmallDoorBlockEntity entity)) {
            return super.useOnBlock(context);
        }
        PlayerEntity player = context.getPlayer();
        if (player == null) {
            return ActionResult.PASS;
        }
        ItemStack stack = context.getStack();
        int uses = stack.getOrDefault(AddonComponents.LOCKPICK_USES, 3);
        if (uses <= 0) {
            return ActionResult.PASS;
        }

        if (player.isSneaking()) {
            if (uses != 3 || player.getItemCooldownManager().isCoolingDown(this)) {
                return ActionResult.PASS;
            }
            if (!world.isClient) {
                entity.jam();
                SmallDoorBlockEntity neighbor = SmallDoorBlock.getNeighborDoorEntity(state, world, lowerPos);
                if (neighbor != null) {
                    neighbor.jam();
                }
                stack.decrement(1);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.playSoundToPlayer(SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
                if (!player.isCreative()) {
                    player.getItemCooldownManager().set(this, GameConstants.ITEM_COOLDOWNS.get(WatheItems.LOCKPICK));
                }
                world.playSound(null, lowerPos.getX() + 0.5f, lowerPos.getY() + 1, lowerPos.getZ() + 0.5f, WatheSounds.ITEM_LOCKPICK_DOOR, SoundCategory.BLOCKS, 1f, 1f);
            }
            return ActionResult.SUCCESS;
        }

        if (entity.isOpen() || entity.isJammed() || entity.isBlasted()) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            SmallDoorBlock.toggleDoor(state, world, entity, lowerPos);
            if (uses == 1) {
                stack.decrement(1);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.playSoundToPlayer(SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
            } else {
                stack.set(AddonComponents.LOCKPICK_USES, uses - 1);
            }
            world.playSound(null, lowerPos.getX() + 0.5f, lowerPos.getY() + 1, lowerPos.getZ() + 0.5f, WatheSounds.ITEM_LOCKPICK_DOOR, SoundCategory.BLOCKS, 1f, 1f);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        int uses = stack.getOrDefault(AddonComponents.LOCKPICK_USES, 3);
        tooltip.add(Text.translatable("item.lansens_roles.military_lockpick.tooltip", uses).formatted(Formatting.GRAY));
    }
}
