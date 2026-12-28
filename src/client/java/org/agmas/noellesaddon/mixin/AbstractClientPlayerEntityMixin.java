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
    private static final Identifier EDICT_WIDE = NoellesAddon.id("textures/entity/edict_wide.png");
    private static final Identifier EDICT_SLIM = NoellesAddon.id("textures/entity/edict_slim.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void lansens_roles$edictSkin(CallbackInfoReturnable<SkinTextures> cir) {
        if (AddonClientSettings.edictTicks > 0) {
            SkinTextures old = cir.getReturnValue();
            Identifier texture = old.model() == SkinTextures.Model.SLIM ? EDICT_SLIM : EDICT_WIDE;
            cir.setReturnValue(new SkinTextures(texture, old.textureUrl(), old.capeTexture(), old.elytraTexture(), old.model(), old.secure()));
        }
    }
}
