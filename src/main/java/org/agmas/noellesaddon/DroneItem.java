package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class DroneItem extends Item {
    public DroneItem(Settings settings) {
        super(settings);
    }

    public static int getBattery(ItemStack stack) {
        return stack.getOrDefault(AddonComponents.DRONE_BATTERY, AddonItems.DRONE_INITIAL_BATTERY);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            DroneEntity drone = new DroneEntity(AddonEntities.DRONE, world);
            Vec3d look = user.getRotationVec(1.0F);
            drone.setPosition(user.getX() + look.x * 1.5, user.getEyeY() - 0.3, user.getZ() + look.z * 1.5);
            drone.setYaw(user.getYaw());
            drone.setPitch(user.getPitch());
            drone.setOwner(user.getUuid());
            drone.setBattery(getBattery(stack));
            world.spawnEntity(drone);
            if (!user.isCreative()) {
                stack.decrement(1);
            }
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("item.lansens_roles.drone.tooltip", getBattery(stack)).formatted(Formatting.GRAY));
    }
}
