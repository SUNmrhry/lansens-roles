package org.agmas.noellesaddon;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class NoellesAddon implements ModInitializer {
    public static final String MOD_ID = "lansens_roles";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        AddonRoles.register();
        AddonItems.register();
        AddonEntities.register();
        AddonSounds.register();
        AddonShop.register();
        AddonAbilities.register();
        AddonWinConditions.register();
        AddonNetworking.register();
        AddonLover.register();
    }
}
