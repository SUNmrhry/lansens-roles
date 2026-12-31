package org.agmas.noellesaddon;

import dev.doctor4t.wathe.block_entity.DoorBlockEntity;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.record.GameRecordManager;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class MilitaryCrowbarItem extends Item implements AdventureUsable {
    public MilitaryCrowbarItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getBlockPos();
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof DoorBlockEntity)) {
            blockEntity = world.getBlockEntity(pos.down());
        }
        PlayerEntity player = context.getPlayer();
        if (!(blockEntity instanceof DoorBlockEntity door) || door.isBlasted() || player == null) {
            return super.useOnBlock(context);
        }
        ItemStack stack = context.getStack();
        int uses = stack.getOrDefault(AddonComponents.CROWBAR_USES, AddonItems.MILITARY_CROWBAR_INITIAL_USES);
        if (uses <= 0) {
            return super.useOnBlock(context);
        }
        player.swingHand(Hand.MAIN_HAND, true);
        if (!world.isClient) {
            world.playSound(null, pos, WatheSounds.ITEM_CROWBAR_PRY, SoundCategory.BLOCKS, 2.5F, 1.0F);
            door.blast();
            if (uses <= 1) {
                stack.decrement(1);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.playSoundToPlayer(SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.PLAYERS, 1.0F, 1.0F);
                }
            } else {
                stack.set(AddonComponents.CROWBAR_USES, uses - 1);
            }
            if (!player.isCreative()) {
                player.getItemCooldownManager().set(this, GameConstants.ITEM_COOLDOWNS.get(this));
            }
            if (player instanceof ServerPlayerEntity serverPlayer) {
                NbtCompound extra = new NbtCompound();
                GameRecordManager.putBlockPos(extra, "pos", door.getPos());
                GameRecordManager.recordItemUse(serverPlayer, Registries.ITEM.getId(this), null, extra);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        int uses = stack.getOrDefault(AddonComponents.CROWBAR_USES, AddonItems.MILITARY_CROWBAR_INITIAL_USES);
        tooltip.add(Text.translatable("item.lansens_roles.military_crowbar.tooltip", uses).formatted(Formatting.GRAY));
    }
}
