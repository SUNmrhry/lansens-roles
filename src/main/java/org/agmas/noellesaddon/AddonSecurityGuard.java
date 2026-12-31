package org.agmas.noellesaddon;

import dev.doctor4t.wathe.block.SmallDoorBlock;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheBlocks;
import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class AddonSecurityGuard {
    public static final int COOLDOWN = 30 * 20;
    public static final int CHARGE_AMOUNT = 5;
    public static final int CHARGE_COST = 50;

    public static void giveStartingItems(ServerPlayerEntity player) {
        player.giveItemStack(new ItemStack(AddonItems.MILITARY_CROWBAR));
        player.giveItemStack(new ItemStack(AddonItems.DRONE));
    }

    public static boolean hasDrone(PlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i).getItem() instanceof DroneItem) {
                return true;
            }
        }
        return false;
    }

    public static boolean charge(PlayerEntity player) {
        boolean charged = false;
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() instanceof DroneItem) {
                stack.set(AddonComponents.DRONE_BATTERY, DroneItem.getBattery(stack) + CHARGE_AMOUNT);
                charged = true;
            }
        }
        return charged;
    }

    public static void use(ServerPlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (!game.isRole(player, AddonRoles.SECURITY_GUARD) || !GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.guardControlling) {
            stopControl(player, state, true);
            return;
        }
        if (state.guardCooldown > 0) {
            player.sendMessage(Text.translatable("hud.lansens_roles.guard.cooldown", (state.guardCooldown + 19) / 20).formatted(Formatting.RED), true);
            return;
        }
        DroneEntity drone = findDrone(player);
        if (drone == null) {
            player.sendMessage(Text.translatable("hud.lansens_roles.guard.no_drone").formatted(Formatting.RED), true);
            return;
        }
        state.guardControlling = true;
        state.guardDroneId = drone.getId();
        state.sync();
    }

    public static void stopControl(ServerPlayerEntity player, AddonAbilityStateComponent state, boolean setCooldown) {
        state.guardControlling = false;
        state.guardDroneId = -1;
        if (setCooldown && GameFunctions.isPlayerPlayingAndAlive(player)) {
            state.guardCooldown = COOLDOWN;
        }
        state.sync();
    }

    public static DroneEntity findDrone(ServerPlayerEntity player) {
        for (DroneEntity drone : player.getServerWorld().getEntitiesByClass(DroneEntity.class, player.getBoundingBox().expand(512.0), drone -> drone.ownedBy(player))) {
            return drone;
        }
        return null;
    }

    public static void handleControl(ServerPlayerEntity player, DroneControlPayload payload) {
        if (!GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.guardControlling) {
            return;
        }
        if (player.getServerWorld().getEntityById(state.guardDroneId) instanceof DroneEntity drone) {
            drone.setInputs(payload);
        }
    }

    public static void openDoor(ServerPlayerEntity player, int x, int y, int z) {
        if (!GameFunctions.isPlayerPlayingAndAlive(player)) {
            return;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (!state.guardControlling) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        if (!(world.getEntityById(state.guardDroneId) instanceof DroneEntity)) {
            return;
        }
        BlockPos pos = new BlockPos(x, y, z);
        BlockState blockState = world.getBlockState(pos);
        if (!blockState.isOf(WatheBlocks.SMALL_GLASS_DOOR)) {
            return;
        }
        BlockPos lowerPos = blockState.get(SmallDoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        if (!(world.getBlockEntity(lowerPos) instanceof SmallDoorBlockEntity entity)) {
            return;
        }
        if (entity.isOpen() || entity.isJammed() || entity.isBlasted()) {
            return;
        }
        SmallDoorBlock.toggleDoor(blockState, world, entity, lowerPos);
        world.playSound(null, lowerPos.getX() + 0.5, lowerPos.getY() + 1, lowerPos.getZ() + 0.5,
                WatheSounds.ITEM_LOCKPICK_DOOR, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    public static void recallDrone(ServerPlayerEntity player, DroneEntity drone) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
        if (state.guardControlling && state.guardDroneId == drone.getId()) {
            stopControl(player, state, false);
        }
        ItemStack stack = new ItemStack(AddonItems.DRONE);
        stack.set(AddonComponents.DRONE_BATTERY, drone.getBattery());
        if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
        drone.discard();
    }

    public static void onDeath(ServerPlayerEntity victim) {
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(victim);
        if (state.guardControlling) {
            state.guardControlling = false;
            state.guardDroneId = -1;
            state.guardCooldown = COOLDOWN;
            state.sync();
        }
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.guardCooldown > 0) {
                state.guardCooldown--;
                if (state.guardCooldown % 20 == 0) {
                    state.sync();
                }
            }
            if (state.guardControlling
                    && (!GameFunctions.isPlayerPlayingAndAlive(player)
                    || !(player.getServerWorld().getEntityById(state.guardDroneId) instanceof DroneEntity))) {
                stopControl(player, state, GameFunctions.isPlayerPlayingAndAlive(player));
            }
        }
    }

    public static void clearDrones(ServerWorld world) {
        Box box = new Box(-30000000.0, world.getBottomY() - 64.0, -30000000.0, 30000000.0, world.getTopY(), 30000000.0);
        for (DroneEntity drone : world.getEntitiesByClass(DroneEntity.class, box, drone -> true)) {
            drone.discard();
        }
    }
}
