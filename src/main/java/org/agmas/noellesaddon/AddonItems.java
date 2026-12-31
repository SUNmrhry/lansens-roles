package org.agmas.noellesaddon;

import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class AddonItems {
    public static final int MILITARY_REVOLVER_COOLDOWN = 10 * 20;
    public static final int MILITARY_REVOLVER_INITIAL_COOLDOWN = 45 * 20;
    public static final int MILITARY_REVOLVER_INITIAL_USES = 6;
    public static final int MILITARY_KNIFE_INITIAL_USES = 6;
    public static final int MILITARY_CROWBAR_INITIAL_USES = 3;
    public static final int DRONE_INITIAL_BATTERY = 15;
    public static final int MILITARY_CROWBAR_COOLDOWN = 10 * 20;

    public static final Item MILITARY_REVOLVER = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("military_revolver"),
            new MilitaryRevolverItem(new Item.Settings().maxCount(1).component(AddonComponents.REVOLVER_USES, MILITARY_REVOLVER_INITIAL_USES))
    );

    public static final Item MILITARY_LOCKPICK = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("military_lockpick"),
            new MilitaryLockpickItem(new Item.Settings().maxCount(1).component(AddonComponents.LOCKPICK_USES, 3))
    );

    public static final Item MILITARY_KNIFE = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("military_knife"),
            new MilitaryKnifeItem(new Item.Settings().maxCount(1).component(AddonComponents.KNIFE_USES, MILITARY_KNIFE_INITIAL_USES))
    );

    public static final Item FAKE_KNIFE = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("fake_knife"),
            new FakeKnifeItem(new Item.Settings().maxCount(1))
    );

    public static final Item FAKE_REVOLVER = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("fake_revolver"),
            new FakeRevolverItem(new Item.Settings().maxCount(1))
    );

    public static final Item OIL_BARREL = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("oil_barrel"),
            new OilBarrelItem(new Item.Settings().maxCount(1))
    );

    public static final Item LIGHTER = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("lighter"),
            new LighterItem(new Item.Settings().maxCount(1))
    );

    public static final Item MILITARY_CROWBAR = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("military_crowbar"),
            new MilitaryCrowbarItem(new Item.Settings().maxCount(1).component(AddonComponents.CROWBAR_USES, MILITARY_CROWBAR_INITIAL_USES))
    );

    public static final Item DRONE = Registry.register(
            Registries.ITEM,
            NoellesAddon.id("drone"),
            new DroneItem(new Item.Settings().maxCount(1).component(AddonComponents.DRONE_BATTERY, DRONE_INITIAL_BATTERY))
    );

    public static void register() {
        GameConstants.ITEM_COOLDOWNS.put(MILITARY_REVOLVER, MILITARY_REVOLVER_COOLDOWN);
        GameConstants.ITEM_COOLDOWNS.put(FAKE_REVOLVER, MILITARY_REVOLVER_COOLDOWN);
        GameConstants.ITEM_COOLDOWNS.put(MILITARY_KNIFE, GameConstants.ITEM_COOLDOWNS.get(WatheItems.KNIFE));
        GameConstants.ITEM_COOLDOWNS.put(OIL_BARREL, AddonArsonist.OIL_BARREL_COOLDOWN);
        GameConstants.ITEM_COOLDOWNS.put(MILITARY_CROWBAR, MILITARY_CROWBAR_COOLDOWN);
    }
}
