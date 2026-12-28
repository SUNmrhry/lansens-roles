package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class OilBarrelItem extends Item {
    public OilBarrelItem(Settings settings) {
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
        if (player.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof PlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 3.0);
        if (!(hit instanceof EntityHitResult entityHit) || !(entityHit.getEntity() instanceof PlayerEntity target)) {
            return TypedActionResult.fail(stack);
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.arsonistOiled.contains(target.getUuid())) {
            state.arsonistOiled.add(target.getUuid());
            state.sync();
        }
        player.playSoundToPlayer(SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.getItemCooldownManager().set(this, AddonArsonist.OIL_BARREL_COOLDOWN);
        return TypedActionResult.success(stack);
    }
}
