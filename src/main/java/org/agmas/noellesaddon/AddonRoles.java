package org.agmas.noellesaddon;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.entity.player.PlayerEntity;

public final class AddonRoles {
    public static final int NEUTRAL_COLOR = 0x4B6E4B;
    public static final int PREACHER_COLOR = 0xE6D8A8;

    public static final Role LIEUTENANT = WatheRoles.registerRole(new Role(
            NoellesAddon.id("lieutenant"),
            NEUTRAL_COLOR,
            false,
            false,
            Role.MoodType.FAKE,
            -1,
            false
    ));

    public static final Role SOLDIER = WatheRoles.registerRole(new Role(
            NoellesAddon.id("soldier"),
            NEUTRAL_COLOR,
            false,
            false,
            Role.MoodType.REAL,
            WatheRoles.CIVILIAN.getMaxSprintTime(),
            false
    ));

    public static final Role PREACHER = WatheRoles.registerRole(new Role(
            NoellesAddon.id("preacher"),
            PREACHER_COLOR,
            true,
            false,
            Role.MoodType.REAL,
            WatheRoles.CIVILIAN.getMaxSprintTime(),
            false
    ));

    public static final int ATHLETE_COLOR = 0xF0A030;

    public static final Role ATHLETE = WatheRoles.registerRole(new Role(
            NoellesAddon.id("athlete"),
            ATHLETE_COLOR,
            true,
            false,
            Role.MoodType.REAL,
            -1,
            false
    ));

    public static final int AGENT_COLOR = 0xC0392B;

    public static final Role AGENT = WatheRoles.registerRole(new Role(
            NoellesAddon.id("agent"),
            AGENT_COLOR,
            false,
            true,
            Role.MoodType.FAKE,
            -1,
            true
    ));

    public static void register() {
        SOLDIER.setAppearanceCondition(context -> false);
    }

    public static boolean usesLieutenantShop(GameWorldComponent game, PlayerEntity player) {
        return game.isRole(player, LIEUTENANT) || game.isRole(player, SOLDIER);
    }
}
