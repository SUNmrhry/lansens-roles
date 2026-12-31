package org.agmas.noellesaddon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.UUID;

public class DroneEntity extends Entity {
    private static final TrackedData<Integer> BATTERY = DataTracker.registerData(DroneEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private UUID owner;
    private int moveChargeTicks;
    private boolean inputForward;
    private boolean inputBack;
    private boolean inputLeft;
    private boolean inputRight;
    private boolean inputUp;
    private boolean inputDown;
    private int inputTimeout;

    public DroneEntity(EntityType<? extends DroneEntity> entityType, World world) {
        super(entityType, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(BATTERY, AddonItems.DRONE_INITIAL_BATTERY);
    }

    public int getBattery() {
        return this.dataTracker.get(BATTERY);
    }

    public void setBattery(int battery) {
        this.dataTracker.set(BATTERY, battery);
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

    public void setInputs(DroneControlPayload payload) {
        this.inputForward = payload.forward();
        this.inputBack = payload.back();
        this.inputLeft = payload.left();
        this.inputRight = payload.right();
        this.inputUp = payload.up();
        this.inputDown = payload.down();
        this.inputTimeout = 5;
        this.setYaw(payload.yaw());
        this.setPitch(payload.pitch());
    }

    private void clearInputs() {
        this.inputForward = false;
        this.inputBack = false;
        this.inputLeft = false;
        this.inputRight = false;
        this.inputUp = false;
        this.inputDown = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            return;
        }
        if (this.getY() < this.getWorld().getBottomY() - 64) {
            this.returnToOwner();
            return;
        }
        if (this.inputTimeout > 0 && --this.inputTimeout == 0) {
            this.clearInputs();
        }
        boolean moving = this.inputForward || this.inputBack || this.inputLeft || this.inputRight || this.inputUp || this.inputDown;
        if (!moving) {
            this.moveChargeTicks = 0;
            return;
        }
        if (this.moveChargeTicks <= 0) {
            int battery = this.getBattery();
            if (battery <= 0) {
                return;
            }
            this.setBattery(battery - 1);
            this.moveChargeTicks = 20;
        }
        this.moveChargeTicks--;
        double forward = (this.inputForward ? 1 : 0) - (this.inputBack ? 1 : 0);
        double strafe = (this.inputRight ? 1 : 0) - (this.inputLeft ? 1 : 0);
        double yawRad = Math.toRadians(this.getYaw());
        double dx = -Math.sin(yawRad) * forward - Math.cos(yawRad) * strafe;
        double dz = Math.cos(yawRad) * forward - Math.sin(yawRad) * strafe;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 1.0) {
            dx /= length;
            dz /= length;
        }
        double dy = (this.inputUp ? 1 : 0) - (this.inputDown ? 1 : 0);
        this.setPosition(this.getX() + dx * 0.35, this.getY() + dy * 0.25, this.getZ() + dz * 0.35);
    }

    private void returnToOwner() {
        if (this.owner == null || !(this.getWorld() instanceof ServerWorld world)) {
            this.discard();
            return;
        }
        ServerPlayerEntity ownerPlayer = world.getServer().getPlayerManager().getPlayer(this.owner);
        if (ownerPlayer == null) {
            this.discard();
            return;
        }
        AddonSecurityGuard.recallDrone(ownerPlayer, this);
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
        nbt.putInt("Battery", this.getBattery());
        nbt.putString("Owner", this.owner == null ? "" : this.owner.toString());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        this.setBattery(nbt.getInt("Battery"));
        String ownerString = nbt.getString("Owner");
        this.owner = ownerString.isEmpty() ? null : UUID.fromString(ownerString);
    }
}
