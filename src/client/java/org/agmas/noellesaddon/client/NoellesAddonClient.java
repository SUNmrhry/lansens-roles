package org.agmas.noellesaddon.client;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.GetInstinctHighlight;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.item.RevolverItem;
import dev.doctor4t.wathe.util.GunShootPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import org.agmas.noellesaddon.AbilityTogglePayload;
import org.agmas.noellesaddon.AddonAbilityStateComponent;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.ConductorInspectPayload;
import org.agmas.noellesaddon.ConductorInspectS2CPayload;
import org.agmas.noellesaddon.FakeGunShootPayload;
import org.agmas.noellesaddon.FakeRevolverShootHook;
import org.agmas.noellesaddon.MilitaryRevolverShootHook;
import org.agmas.noellesaddon.NoellesAddon;
import org.lwjgl.glfw.GLFW;

public class NoellesAddonClient implements ClientModInitializer {
    private static KeyBinding abilityKey;

    @Override
    public void onInitializeClient() {
        abilityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + NoellesAddon.MOD_ID + ".ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.wathe.keybinds"
        ));

        ClientPlayNetworking.registerGlobalReceiver(ConductorInspectS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new ConductorInspectScreen(payload.stack()))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (abilityKey.wasPressed()) {
                if (client.player == null || client.world == null) {
                    continue;
                }
                GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
                Role ownRole = game.getRole(client.player);
                if (ownRole != null && ownRole.identifier().equals(Identifier.of("noellesroles", "conductor"))) {
                    HitResult hit = RevolverItem.getGunTarget(client.player);
                    int targetId = RevolverItem.resolveTargetFromHitResult(client.world, hit);
                    ClientPlayNetworking.send(new ConductorInspectPayload(targetId));
                } else {
                    ClientPlayNetworking.send(new AbilityTogglePayload());
                }
            }
        });

        MilitaryRevolverShootHook.shoot = user -> {
            HitResult hit = RevolverItem.getGunTarget(user);
            int targetId = RevolverItem.resolveTargetFromHitResult(user.getWorld(), hit);
            ClientPlayNetworking.send(new GunShootPayload(targetId));
            user.setPitch(user.getPitch() - 4.0F);
            RevolverItem.spawnHandParticle();
        };

        FakeRevolverShootHook.shoot = user -> {
            ClientPlayNetworking.send(new FakeGunShootPayload());
            user.setPitch(user.getPitch() - 4.0F);
            RevolverItem.spawnHandParticle();
        };

        GetInstinctHighlight.EVENT.register(target -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) {
                return null;
            }
            GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
            Role role = game.getRole(client.player);
            if (role == AddonRoles.LIEUTENANT) {
                if (!(target instanceof PlayerEntity targetPlayer)) {
                    return null;
                }
                if (!GameFunctions.isPlayerPlayingAndAlive(targetPlayer)) {
                    return GetInstinctHighlight.HighlightResult.skip();
                }
                if (game.isRole(targetPlayer, AddonRoles.SOLDIER)) {
                    return GetInstinctHighlight.HighlightResult.withKeybind(0x3A6BFF, GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                }
                return GetInstinctHighlight.HighlightResult.withKeybind(0xBFFF00, GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
            }
            if (role == AddonRoles.SOLDIER) {
                if (target instanceof PlayerEntity targetPlayer
                        && game.isRole(targetPlayer, AddonRoles.LIEUTENANT)
                        && GameFunctions.isPlayerPlayingAndAlive(targetPlayer)) {
                    return GetInstinctHighlight.HighlightResult.withKeybind(AddonRoles.LIEUTENANT.color(), GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                }
                return GetInstinctHighlight.HighlightResult.skip();
            }
            return null;
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            PlayerEntity player = client.player;
            if (player == null || client.world == null) {
                return;
            }
            GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
            if (!GameFunctions.isPlayerAliveAndSurvival(player)) {
                return;
            }
            int right = context.getScaledWindowWidth() - 4;
            int bottom = context.getScaledWindowHeight() - 22;
            int color = AddonRoles.NEUTRAL_COLOR;
            if (game.isRole(player, AddonRoles.LIEUTENANT)) {
                AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
                if (state.used) {
                    Text line = Text.translatable("hud.noellesaddon.ability.exhausted");
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), bottom, color);
                } else {
                    Text line1 = Text.translatable(state.enabled
                            ? "hud.noellesaddon.ability.on"
                            : "hud.noellesaddon.ability.off");
                    Text line2 = Text.translatable(
                            "hud.noellesaddon.ability.hint", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line1, right - client.textRenderer.getWidth(line1), bottom, color);
                    context.drawTextWithShadow(client.textRenderer, line2, right - client.textRenderer.getWidth(line2), bottom + 10, color);
                }
            } else if (game.isRole(player, AddonRoles.SOLDIER)) {
                String boss = "?";
                for (PlayerEntity other : client.world.getPlayers()) {
                    if (game.isRole(other, AddonRoles.LIEUTENANT) && GameFunctions.isPlayerPlayingAndAlive(other)) {
                        boss = other.getName().getString();
                        break;
                    }
                }
                Text line = Text.translatable("hud.noellesaddon.soldier.boss", boss);
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), bottom, color);
            }
        });
    }
}
