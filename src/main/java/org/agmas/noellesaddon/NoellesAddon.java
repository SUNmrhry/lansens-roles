package org.agmas.noellesaddon;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class NoellesAddon implements ModInitializer {
    public static final String MOD_ID = "noellesaddon";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        AddonRoles.register();
        AddonItems.register();
        AddonShop.register();
        AddonAbilities.register();
        AddonWinConditions.register();
        AddonNetworking.register();
    }
}
