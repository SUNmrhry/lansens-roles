package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.api.Role;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Role.class)
public class JesterMoodMixin {
    private static final Identifier JESTER_ID = Identifier.of("noellesroles", "jester");

    @Inject(method = "getMoodType", at = @At("HEAD"), cancellable = true)
    private void noellesaddon$jesterHasNoMood(CallbackInfoReturnable<Role.MoodType> cir) {
        if (((Role) (Object) this).identifier().equals(JESTER_ID)) {
            cir.setReturnValue(Role.MoodType.NONE);
        }
    }
}
