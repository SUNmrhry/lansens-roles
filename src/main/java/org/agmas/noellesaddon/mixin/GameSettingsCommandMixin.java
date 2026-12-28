package org.agmas.noellesaddon.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.doctor4t.wathe.command.GameSettingsCommand;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.agmas.noellesaddon.AddonNetworking;
import org.agmas.noellesaddon.AddonWorldSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameSettingsCommand.class)
public class GameSettingsCommandMixin {
    @Inject(method = "register", at = @At("TAIL"))
    private static void noellesaddon$addLr(CommandDispatcher<ServerCommandSource> dispatcher, CallbackInfo ci) {
        var root = dispatcher.getRoot().getChild("wathe:gameSettings");
        if (root == null) {
            return;
        }
        var set = root.getChild("set");
        if (set == null) {
            return;
        }
        set.addChild(CommandManager.literal("lr")
                .then(CommandManager.argument("role", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            builder.suggest("jester");
                            builder.suggest("pathogen");
                            builder.suggest("attendant");
                            builder.suggest("party_animal");
                            builder.suggest("silencer");
                            builder.suggest("prophet");
                            builder.suggest("arsonist_key");
                            builder.suggest("all");
                            return builder.buildFuture();
                        })
                        .then(CommandManager.argument("enabled", BoolArgumentType.bool())
                                .executes(GameSettingsCommandMixin::setLr)))
                .build());
    }

    private static int setLr(CommandContext<ServerCommandSource> context) {
        String role = StringArgumentType.getString(context, "role");
        boolean enabled = BoolArgumentType.getBool(context, "enabled");
        AddonWorldSettings settings = AddonWorldSettings.KEY.get(context.getSource().getWorld());
        switch (role) {
            case "jester" -> settings.jester = enabled;
            case "pathogen" -> settings.pathogen = enabled;
            case "attendant" -> settings.attendant = enabled;
            case "party_animal" -> settings.partyAnimal = enabled;
            case "silencer" -> settings.silencer = enabled;
            case "prophet" -> settings.prophet = enabled;
            case "arsonist_key" -> settings.arsonistKey = enabled;
            case "all" -> {
                settings.jester = enabled;
                settings.pathogen = enabled;
                settings.attendant = enabled;
                settings.partyAnimal = enabled;
                settings.silencer = enabled;
                settings.prophet = enabled;
                settings.arsonistKey = enabled;
            }
            default -> {
                context.getSource().sendError(Text.translatable("commands.noellesaddon.lr.invalid", role));
                return 0;
            }
        }
        AddonNetworking.broadcastSettings(context.getSource().getWorld());
        context.getSource().sendFeedback(() -> Text.translatable("commands.noellesaddon.lr.set", role,
                Text.translatable(enabled ? "commands.noellesaddon.lr.enabled" : "commands.noellesaddon.lr.disabled")), true);
        return 1;
    }
}
