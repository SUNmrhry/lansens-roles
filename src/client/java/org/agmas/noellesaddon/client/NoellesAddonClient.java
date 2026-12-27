package org.agmas.noellesaddon.client;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.GetInstinctHighlight;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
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
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.agmas.noellesaddon.AbilitySuccessS2CPayload;
import org.agmas.noellesaddon.AbilityTogglePayload;
import org.agmas.noellesaddon.AddonAbilityStateComponent;
import org.agmas.noellesaddon.AddonAttendant;
import org.agmas.noellesaddon.AddonPreacher;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.AttendantInspectPayload;
import org.agmas.noellesaddon.AttendantInspectS2CPayload;
import org.agmas.noellesaddon.FakeGunShootPayload;
import org.agmas.noellesaddon.FakeRevolverShootHook;
import org.agmas.noellesaddon.MilitaryRevolverShootHook;
import org.agmas.noellesaddon.NoellesAddon;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.agmas.noellesaddon.PathogenSelfInfectPayload;
import org.agmas.noellesaddon.PurifyPayload;
import org.agmas.noellesaddon.WorldSettingsS2CPayload;
import org.lwjgl.glfw.GLFW;

public class NoellesAddonClient implements ClientModInitializer {
    private static KeyBinding abilityKey;
    private static Text successMessage;
    private static int successTicks;
    private static boolean successPartyAnimal;

    @Override
    public void onInitializeClient() {
        abilityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + NoellesAddon.MOD_ID + ".ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.wathe.keybinds"
        ));

        ClientPlayNetworking.registerGlobalReceiver(AttendantInspectS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new AttendantInspectScreen(payload.stack()))));

        ClientPlayNetworking.registerGlobalReceiver(WorldSettingsS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    AddonClientSettings.jester = payload.jester();
                    AddonClientSettings.pathogen = payload.pathogen();
                    AddonClientSettings.attendant = payload.attendant();
                    AddonClientSettings.partyAnimal = payload.partyAnimal();
                    AddonClientSettings.silencer = payload.silencer();
                }));

        ClientPlayNetworking.registerGlobalReceiver(AbilitySuccessS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    successMessage = Text.translatable(payload.partyAnimal()
                            ? "hud.noellesaddon.party_animal.success"
                            : "hud.noellesaddon.silencer.success", payload.targetName());
                    successPartyAnimal = payload.partyAnimal();
                    successTicks = 60;
                }));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (successTicks > 0) {
                successTicks--;
            }
            while (abilityKey.wasPressed()) {
                if (client.player == null || client.world == null) {
                    continue;
                }
                GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
                Role ownRole = game.getRole(client.player);
                Identifier roleId = ownRole == null ? null : ownRole.identifier();
                if (AddonAttendant.ROLE_ID.equals(roleId)) {
                    HitResult hit = RevolverItem.getGunTarget(client.player);
                    int targetId = RevolverItem.resolveTargetFromHitResult(client.world, hit);
                    ClientPlayNetworking.send(new AttendantInspectPayload(targetId));
                } else if (NoellesRolesCompat.isPathogen(client.player)) {
                    ClientPlayNetworking.send(new PathogenSelfInfectPayload());
                } else if (ownRole == AddonRoles.PREACHER) {
                    ClientPlayNetworking.send(new PurifyPayload(findPurifyTarget(client.player)));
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
            AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(player);
            if (state.holyTicks > 0) {
                Text holy = Text.translatable("hud.noellesaddon.holy", (state.holyTicks + 19) / 20);
                context.drawTextWithShadow(client.textRenderer, holy,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(holy)) / 2, 6, AddonRoles.PREACHER_COLOR);
            }
            if (!GameFunctions.isPlayerAliveAndSurvival(player)) {
                return;
            }
            int right = context.getScaledWindowWidth() - 4;
            int bottom = context.getScaledWindowHeight() - 22;
            int lineY = bottom;
            if (successTicks > 0 && successMessage != null) {
                int color = successPartyAnimal ? 0xFF5AC8 : 0xA79BD8;
                context.drawTextWithShadow(client.textRenderer, successMessage,
                        right - client.textRenderer.getWidth(successMessage), bottom, color);
                lineY -= 10;
            }
            if (game.isRole(player, AddonRoles.LIEUTENANT)) {
                if (state.used) {
                    Text line = Text.translatable("hud.noellesaddon.ability.exhausted");
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.NEUTRAL_COLOR);
                } else {
                    Text line1 = Text.translatable(state.enabled
                            ? "hud.noellesaddon.ability.on"
                            : "hud.noellesaddon.ability.off");
                    Text line2 = Text.translatable(
                            "hud.noellesaddon.ability.hint", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line1, right - client.textRenderer.getWidth(line1), lineY, AddonRoles.NEUTRAL_COLOR);
                    context.drawTextWithShadow(client.textRenderer, line2, right - client.textRenderer.getWidth(line2), lineY + 10, AddonRoles.NEUTRAL_COLOR);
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
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.NEUTRAL_COLOR);
            } else if (AddonAttendant.isAttendant(game, player) && AddonClientSettings.attendant) {
                Text line;
                if (state.attendantCooldown > 0) {
                    line = Text.translatable("hud.noellesaddon.attendant.cooldown", (state.attendantCooldown + 19) / 20);
                } else if (PlayerShopComponent.KEY.get(player).getBalance() < AddonAttendant.COST) {
                    line = Text.translatable("hud.noellesaddon.attendant.no_money", abilityKey.getBoundKeyLocalizedText());
                } else {
                    line = Text.translatable("hud.noellesaddon.attendant.inspect", abilityKey.getBoundKeyLocalizedText());
                }
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0x6495ED);
            } else if (NoellesRolesCompat.isPathogen(player) && AddonClientSettings.pathogen) {
                if (!NoellesRolesCompat.hasValidTarget(player)) {
                    Text line = Text.translatable(state.pathogenSelfUsed
                            ? "hud.noellesaddon.pathogen.exhausted"
                            : "hud.noellesaddon.pathogen.self", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0x7FFF00);
                }
            } else if (NoellesRolesCompat.isPartyAnimal(player) && AddonClientSettings.partyAnimal) {
                int cooldown = NoellesRolesCompat.getAbilityCooldown(player);
                Text line = cooldown > 0
                        ? Text.translatable("hud.noellesaddon.party_animal.cooldown", (cooldown + 19) / 20)
                        : Text.translatable("hud.noellesaddon.party_animal.hint");
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0xFF5AC8);
            } else if (NoellesRolesCompat.isSilencer(player) && AddonClientSettings.silencer) {
                int cooldown = NoellesRolesCompat.getAbilityCooldown(player);
                Text line = cooldown > 0
                        ? Text.translatable("hud.noellesaddon.silencer.cooldown", (cooldown + 19) / 20)
                        : Text.translatable("hud.noellesaddon.silencer.hint");
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0xA79BD8);
            } else if (game.isRole(player, AddonRoles.PREACHER)) {
                Text line;
                if (state.purifyTicks > 0) {
                    line = Text.translatable("hud.noellesaddon.purify.channeling");
                } else if (state.purifyCooldown > 0) {
                    line = Text.translatable("hud.noellesaddon.purify.cooldown", (state.purifyCooldown + 19) / 20);
                } else if (PlayerShopComponent.KEY.get(player).getBalance() < AddonPreacher.COST) {
                    line = Text.translatable("hud.noellesaddon.purify.no_money");
                } else {
                    line = Text.translatable("hud.noellesaddon.purify.hint", abilityKey.getBoundKeyLocalizedText());
                }
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.PREACHER_COLOR);
                if (state.purifyTicks > 0) {
                    int barWidth = 80;
                    int barHeight = 6;
                    int x = (context.getScaledWindowWidth() - barWidth) / 2;
                    int y = context.getScaledWindowHeight() - 60;
                    float progress = 1.0F - state.purifyTicks / (float) AddonPreacher.CHANNEL_TICKS;
                    context.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xAA000000);
                    context.fill(x, y, x + (int) (barWidth * progress), y + barHeight, 0xFFE6D8A8);
                    context.drawTextWithShadow(client.textRenderer, line,
                            (context.getScaledWindowWidth() - client.textRenderer.getWidth(line)) / 2, y - 12, AddonRoles.PREACHER_COLOR);
                }
            }
        });
    }

    private static int findPurifyTarget(PlayerEntity player) {
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof PlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 4.0);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof PlayerEntity target) {
            return target.getId();
        }
        return -1;
    }
}
