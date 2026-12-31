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

    public static final int ARSONIST_COLOR = 0xFF8C00;

    public static final Role ARSONIST = WatheRoles.registerRole(new Role(
            NoellesAddon.id("arsonist"),
            ARSONIST_COLOR,
            false,
            false,
            Role.MoodType.REAL,
            -1,
            false
    ));

    public static final int AUXILIARY_POLICE_COLOR = 0x3A7BD5;

    public static final Role AUXILIARY_POLICE = WatheRoles.registerRole(new Role(
            NoellesAddon.id("auxiliary_police"),
            AUXILIARY_POLICE_COLOR,
            true,
            false,
            Role.MoodType.REAL,
            WatheRoles.CIVILIAN.getMaxSprintTime(),
            false
    ));

    public static final int SCHRODINGER_CAT_COLOR = 0x9E8CB8;

    public static final Role SCHRODINGER_CAT = WatheRoles.registerRole(new Role(
            NoellesAddon.id("schrodinger_cat"),
            SCHRODINGER_CAT_COLOR,
            false,
            false,
            Role.MoodType.NONE,
            -1,
            false
    ));

    public static final int COUNT_COLOR = 0x8E44AD;

    public static final Role COUNT = WatheRoles.registerRole(new Role(
            NoellesAddon.id("count"),
            COUNT_COLOR,
            false,
            true,
            Role.MoodType.FAKE,
            -1,
            true
    ));

    public static final int ROBOT_COLOR = 0x8E9AA6;

    public static final Role ROBOT = WatheRoles.registerRole(new Role(
            NoellesAddon.id("robot"),
            ROBOT_COLOR,
            true,
            false,
            Role.MoodType.NONE,
            WatheRoles.CIVILIAN.getMaxSprintTime(),
            false
    ));

    public static final int SECURITY_GUARD_COLOR = 0x4C6B8A;

    public static final Role SECURITY_GUARD = WatheRoles.registerRole(new Role(
            NoellesAddon.id("security_guard"),
            SECURITY_GUARD_COLOR,
            true,
            false,
            Role.MoodType.REAL,
            WatheRoles.CIVILIAN.getMaxSprintTime(),
            false
    ));

    public static void register() {
        SOLDIER.setAppearanceCondition(context -> false);
        SCHRODINGER_CAT.setAppearanceCondition(context -> context.getTotalPlayerCount() >= 8);
    }

    public static boolean usesLieutenantShop(GameWorldComponent game, PlayerEntity player) {
        return game.isRole(player, LIEUTENANT) || game.isRole(player, SOLDIER);
    }
}
