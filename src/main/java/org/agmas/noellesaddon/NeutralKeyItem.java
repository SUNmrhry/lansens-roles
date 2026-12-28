package org.agmas.noellesaddon;

import dev.doctor4t.wathe.block.SmallDoorBlock;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.index.WatheSounds;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class NeutralKeyItem extends Item implements AdventureUsable {
    public NeutralKeyItem(Settings settings) {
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
        if (entity.isJammed() || entity.isBlasted()) {
            return ActionResult.PASS;
        }
        if (player.getItemCooldownManager().isCoolingDown(this)) {
            return ActionResult.PASS;
        }
        if (!world.isClient) {
            SmallDoorBlock.toggleDoor(state, world, entity, lowerPos);
            if (!player.isCreative()) {
                player.getItemCooldownManager().set(this, AddonItems.NEUTRAL_KEY_COOLDOWN);
            }
            world.playSound(null, lowerPos.getX() + 0.5f, lowerPos.getY() + 1, lowerPos.getZ() + 0.5f, WatheSounds.ITEM_KEY_DOOR, SoundCategory.BLOCKS, 1f, 1f);
        }
        return ActionResult.SUCCESS;
    }
}
