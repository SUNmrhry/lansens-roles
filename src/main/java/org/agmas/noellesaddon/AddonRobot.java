package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class AddonRobot {
    public static final int SCAN_TICKS = 5 * 20;
    public static final double SCAN_RANGE = 5.0;
    public static final int SCAN_COLOR = 0x808080;
    public static final Identifier HUD_FLAG = NoellesAddon.id("hud/flag_robot");
    public static final Identifier KNOCKBACK_MODIFIER_ID = NoellesAddon.id("robot_knockback_resistance");

    private AddonRobot() {
    }

    public static boolean isRobot(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.ROBOT);
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            EntityAttributeInstance resistance = player.getAttributeInstance(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE);
            if (resistance == null) {
                continue;
            }
            boolean active = isRobot(player) && GameFunctions.isPlayerPlayingAndAlive(player);
            if (active) {
                if (!resistance.hasModifier(KNOCKBACK_MODIFIER_ID)) {
                    resistance.addTemporaryModifier(new EntityAttributeModifier(
                            KNOCKBACK_MODIFIER_ID, 0.8, EntityAttributeModifier.Operation.ADD_VALUE));
                }
            } else if (resistance.hasModifier(KNOCKBACK_MODIFIER_ID)) {
                resistance.removeModifier(KNOCKBACK_MODIFIER_ID);
            }
        }
    }
}
