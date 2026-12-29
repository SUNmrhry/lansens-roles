package org.agmas.noellesaddon;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public final class AddonRobot {
    public static final int SCAN_TICKS = 5 * 20;
    public static final double SCAN_RANGE = 5.0;
    public static final int SCAN_COLOR = 0x808080;
    public static final Identifier HUD_FLAG = NoellesAddon.id("hud/flag_robot");

    private AddonRobot() {
    }

    public static boolean isRobot(PlayerEntity player) {
        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        return game.isRole(player, AddonRoles.ROBOT);
    }
}
