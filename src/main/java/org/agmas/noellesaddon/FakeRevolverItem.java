package org.agmas.noellesaddon;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FakeRevolverItem extends Item {
    public FakeRevolverItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient && FakeRevolverShootHook.shoot != null) {
            FakeRevolverShootHook.shoot.accept(user);
        }
        return TypedActionResult.consume(user.getStackInHand(hand));
    }
}
