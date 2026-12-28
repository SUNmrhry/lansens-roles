package org.agmas.noellesaddon.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.agmas.noellesaddon.NoellesAddon;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    private static final Identifier BLACK_SKIN = NoellesAddon.id("textures/entity/black_skin.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void noellesaddon$blackSkin(CallbackInfoReturnable<SkinTextures> cir) {
        if (AddonClientSettings.edictTicks > 0) {
            SkinTextures old = cir.getReturnValue();
            cir.setReturnValue(new SkinTextures(BLACK_SKIN, old.textureUrl(), old.capeTexture(), old.elytraTexture(), old.model(), old.secure()));
        }
    }
}
