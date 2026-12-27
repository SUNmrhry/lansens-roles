package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.PlayerShopComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(PlayerShopComponent.class)
public interface PlayerShopComponentAccessor {
    @Accessor("cooldowns")
    Map<String, Integer> getCooldowns();
}
