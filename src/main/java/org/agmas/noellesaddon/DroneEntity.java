package org.agmas.noellesaddon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.UUID;

public class DroneEntity extends Entity {
    private UUID owner;

    public DroneEntity(EntityType<? extends DroneEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
    }

    public UUID getOwner() {
        return this.owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public boolean ownedBy(PlayerEntity player) {
        return this.owner != null && this.owner.equals(player.getUuid());
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        if (this.owner != null && !this.owner.equals(player.getUuid())) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity serverPlayer) {
            AddonSecurityGuard.recallDrone(serverPlayer, this);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putString("Owner", this.owner == null ? "" : this.owner.toString());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        String ownerString = nbt.getString("Owner");
        this.owner = ownerString.isEmpty() ? null : UUID.fromString(ownerString);
    }
}
