package org.agmas.noellesaddon.client;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.event.AllowPlayerChat;
import dev.doctor4t.wathe.api.event.GetInstinctHighlight;
import dev.doctor4t.wathe.api.event.ShouldAllowSuppressedKey;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.item.KnifeItem;
import dev.doctor4t.wathe.item.RevolverItem;
import dev.doctor4t.wathe.util.GunShootPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.BlockHitResult;
import org.agmas.noellesaddon.AbilitySuccessS2CPayload;
import org.agmas.noellesaddon.AbilityTogglePayload;
import org.agmas.noellesaddon.AddonAbilityStateComponent;
import org.agmas.noellesaddon.AddonEntities;
import org.agmas.noellesaddon.AddonItems;
import org.agmas.noellesaddon.DroneEntity;
import org.agmas.noellesaddon.DroneSwitchPayload;
import org.agmas.noellesaddon.AddonArsonist;
import org.agmas.noellesaddon.AddonAthlete;
import org.agmas.noellesaddon.AddonAttendant;
import org.agmas.noellesaddon.AddonPreacher;
import org.agmas.noellesaddon.AddonProphet;
import org.agmas.noellesaddon.AddonRoles;
import org.agmas.noellesaddon.ArsonistCountdownS2CPayload;
import org.agmas.noellesaddon.AttendantInspectPayload;
import org.agmas.noellesaddon.AttendantInspectS2CPayload;
import org.agmas.noellesaddon.CenterMessageS2CPayload;
import org.agmas.noellesaddon.EdictS2CPayload;
import org.agmas.noellesaddon.FakeGunShootPayload;
import org.agmas.noellesaddon.FakeRevolverShootHook;
import org.agmas.noellesaddon.MilitaryKnifeStabHook;
import org.agmas.noellesaddon.MilitaryKnifeStabPayload;
import org.agmas.noellesaddon.MilitaryRevolverShootHook;
import org.agmas.noellesaddon.MilitaryRevolverShootPayload;
import org.agmas.noellesaddon.AddonRobot;
import org.agmas.noellesaddon.NoellesAddon;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.agmas.noellesaddon.PathogenSelfInfectPayload;
import org.agmas.noellesaddon.ProphetDeathS2CPayload;
import org.agmas.noellesaddon.ProphetUsePayload;
import org.agmas.noellesaddon.PurifyPayload;
import org.agmas.noellesaddon.WorldSettingsS2CPayload;
import org.agmas.noellesaddon.mixin.ItemCooldownEntryAccessor;
import org.agmas.noellesaddon.mixin.ItemCooldownManagerAccessor;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;

public class NoellesAddonClient implements ClientModInitializer {
    private static KeyBinding abilityKey;
    private static KeyBinding dronePrevKey;
    private static KeyBinding droneNextKey;
    private static Text successMessage;
    private static int successTicks;
    private static boolean successPartyAnimal;
    private static Text prophetDeathMessage;
    private static int prophetDeathTicks;
    private static boolean prophetCameraActive;
    private static boolean droneCameraActive;
    private static Text centerMessage;
    private static int centerMessageTicks;
    private static int robotScanTicks;

    @Override
    public void onInitializeClient() {
        abilityKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + NoellesAddon.MOD_ID + ".ability",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.wathe.keybinds"
        ));
        dronePrevKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + NoellesAddon.MOD_ID + ".drone_prev",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_COMMA,
                "category.wathe.keybinds"
        ));
        droneNextKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key." + NoellesAddon.MOD_ID + ".drone_next",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_PERIOD,
                "category.wathe.keybinds"
        ));

        EntityModelLayerRegistry.registerModelLayer(DroneEntityRenderer.LAYER, DroneEntityModel::getTexturedModelData);
        EntityRendererRegistry.register(AddonEntities.DRONE, DroneEntityRenderer::new);

        ShouldAllowSuppressedKey.EVENT.register(keyBinding -> {
            MinecraftClient client = MinecraftClient.getInstance();
            return client.player != null && keyBinding == client.options.jumpKey && AddonAthlete.isAthlete(client.player);
        });

        AllowPlayerChat.EVENT.register(player -> AddonClientSettings.edictTicks <= 0
                && AddonAbilityStateComponent.KEY.get(player).silencedTicks <= 0);

        ClientPlayNetworking.registerGlobalReceiver(AttendantInspectS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> context.client().setScreen(new AttendantInspectScreen(payload.stack()))));

        ClientPlayNetworking.registerGlobalReceiver(WorldSettingsS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    AddonClientSettings.jester = payload.jester();
                    AddonClientSettings.pathogen = payload.pathogen();
                    AddonClientSettings.attendant = payload.attendant();
                    AddonClientSettings.partyAnimal = payload.partyAnimal();
                    AddonClientSettings.silencer = payload.silencer();
                    AddonClientSettings.prophet = payload.prophet();
                }));

        ClientPlayNetworking.registerGlobalReceiver(EdictS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> AddonClientSettings.edictTicks = payload.ticks()));

        ClientPlayNetworking.registerGlobalReceiver(ArsonistCountdownS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> AddonClientSettings.arsonistCountdownTicks = payload.ticks()));

        ClientPlayNetworking.registerGlobalReceiver(CenterMessageS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    centerMessage = Text.translatable(payload.translationKey());
                    centerMessageTicks = 60;
                }));

        ClientPlayNetworking.registerGlobalReceiver(AbilitySuccessS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    successMessage = Text.translatable(payload.partyAnimal()
                            ? "hud.lansens_roles.party_animal.success"
                            : "hud.lansens_roles.silencer.success", payload.targetName());
                    successPartyAnimal = payload.partyAnimal();
                    successTicks = 60;
                }));

        ClientPlayNetworking.registerGlobalReceiver(ProphetDeathS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    prophetDeathMessage = Text.translatable("hud.lansens_roles.prophet.death_prefix", payload.victimName())
                            .append(Text.translatable(payload.killerRoleKey()).withColor(payload.killerColor()));
                    prophetDeathTicks = 100;
                }));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (successTicks > 0) {
                successTicks--;
            }
            if (prophetDeathTicks > 0) {
                prophetDeathTicks--;
            }
            if (AddonClientSettings.edictTicks > 0) {
                AddonClientSettings.edictTicks--;
            }
            if (AddonClientSettings.arsonistCountdownTicks > 0) {
                AddonClientSettings.arsonistCountdownTicks--;
            }
            if (centerMessageTicks > 0) {
                centerMessageTicks--;
            }
            if (client.player != null && client.world != null) {
                if (GameWorldComponent.KEY.get(client.world).isRole(client.player, AddonRoles.ROBOT)
                        && GameFunctions.isPlayerPlayingAndAlive(client.player) && client.player.isSneaking()) {
                    robotScanTicks++;
                } else {
                    robotScanTicks = 0;
                }
                AddonAbilityStateComponent prophetState = AddonAbilityStateComponent.KEY.get(client.player);
                if (prophetState.silencedTicks > 0) {
                    prophetState.silencedTicks--;
                }
                boolean spectating = AddonClientSettings.prophet && AddonProphet.isProphet(client.player) && prophetState.prophetSpectateTicks > 0 && prophetState.prophetTarget != null;
                if (spectating) {
                    Entity target = client.world.getPlayerByUuid(prophetState.prophetTarget);
                    if (target != null && target != client.player) {
                        client.setCameraEntity(target);
                        prophetCameraActive = true;
                    } else if (prophetCameraActive) {
                        client.setCameraEntity(client.player);
                        prophetCameraActive = false;
                    }
                } else if (prophetCameraActive) {
                    client.setCameraEntity(client.player);
                    prophetCameraActive = false;
                }
                if (prophetState.guardControlling && client.world.getEntityById(prophetState.guardDroneId) instanceof DroneEntity drone) {
                    client.setCameraEntity(drone);
                    droneCameraActive = true;
                } else if (droneCameraActive) {
                    client.setCameraEntity(client.player);
                    droneCameraActive = false;
                }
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
                } else if (AddonProphet.isProphet(client.player)) {
                    if (AddonClientSettings.prophet) {
                        ClientPlayNetworking.send(new ProphetUsePayload(findProphetTarget(client.player)));
                    }
                } else {
                    ClientPlayNetworking.send(new AbilityTogglePayload());
                }
            }
            if (isDroneControlling()) {
                while (dronePrevKey.wasPressed()) {
                    ClientPlayNetworking.send(new DroneSwitchPayload(-1));
                }
                while (droneNextKey.wasPressed()) {
                    ClientPlayNetworking.send(new DroneSwitchPayload(1));
                }
            }
        });

        MilitaryRevolverShootHook.shoot = user -> {
            HitResult hit = RevolverItem.getGunTarget(user);
            int targetId = RevolverItem.resolveTargetFromHitResult(user.getWorld(), hit);
            ClientPlayNetworking.send(new MilitaryRevolverShootPayload(targetId));
            user.setPitch(user.getPitch() - 4.0F);
            RevolverItem.spawnHandParticle();
        };

        FakeRevolverShootHook.shoot = user -> {
            ClientPlayNetworking.send(new FakeGunShootPayload());
            user.setPitch(user.getPitch() - 4.0F);
            RevolverItem.spawnHandParticle();
        };

        MilitaryKnifeStabHook.stab = user -> {
            HitResult hit = ProjectileUtil.getCollision(user,
                    entity -> entity instanceof PlayerEntity target && GameFunctions.isPlayerAliveAndSurvival(target), 3.0);
            if (hit instanceof EntityHitResult entityHit) {
                ClientPlayNetworking.send(new MilitaryKnifeStabPayload(entityHit.getEntity().getId()));
            } else if (hit instanceof BlockHitResult blockHit) {
                RevolverItem.findSleepingPlayerOnBed(user.getWorld(), blockHit)
                        .ifPresent(target -> ClientPlayNetworking.send(new MilitaryKnifeStabPayload(target.getId())));
            }
        };

        GetInstinctHighlight.EVENT.register(target -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) {
                return null;
            }
            GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
            Role role = game.getRole(client.player);
            if (AddonClientSettings.prophet && role != null && role.identifier().equals(AddonProphet.ROLE_ID)
                    && target instanceof PlayerBodyEntity body) {
                AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(client.player);
                if (state.prophetCorpseTicks > 0 && state.prophetCorpseTarget != null && state.prophetCorpseTarget.equals(body.getPlayerUuid())) {
                    return GetInstinctHighlight.HighlightResult.always(role.color(), GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                }
            }
            if (role == AddonRoles.ROBOT) {
                if (robotScanTicks >= AddonRobot.SCAN_TICKS && target instanceof PlayerEntity targetPlayer
                        && targetPlayer != client.player && GameFunctions.isPlayerPlayingAndAlive(targetPlayer)
                        && client.player.squaredDistanceTo(targetPlayer) <= AddonRobot.SCAN_RANGE * AddonRobot.SCAN_RANGE) {
                    return GetInstinctHighlight.HighlightResult.always(AddonRobot.SCAN_COLOR, GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                }
                return GetInstinctHighlight.HighlightResult.skip();
            }
            if (role == AddonRoles.ARSONIST) {
                if (target instanceof PlayerEntity targetPlayer) {
                    if (!GameFunctions.isPlayerPlayingAndAlive(targetPlayer)) {
                        return GetInstinctHighlight.HighlightResult.skip();
                    }
                    AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(client.player);
                    if (state.arsonistOiled.contains(targetPlayer.getUuid())) {
                        return GetInstinctHighlight.HighlightResult.withKeybind(AddonArsonist.HIGHLIGHT_COLOR, GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                    }
                    return GetInstinctHighlight.HighlightResult.withKeybind(0xFFFF00, GetInstinctHighlight.HighlightResult.PRIORITY_HIGH);
                }
                return null;
            }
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
            if (client.options.getPerspective().isFirstPerson() && player.getMainHandStack().isOf(AddonItems.MILITARY_KNIFE)) {
                int centerX = context.getScaledWindowWidth() / 2;
                int centerY = context.getScaledWindowHeight() / 2;
                if (!player.getItemCooldownManager().isCoolingDown(AddonItems.MILITARY_KNIFE)
                        && KnifeItem.getKnifeTarget(player) instanceof EntityHitResult) {
                    context.drawGuiTexture(Identifier.of("wathe", "hud/knife_attack"), centerX - 5, centerY + 5, 10, 7);
                } else {
                    float progress = 1.0F - player.getItemCooldownManager().getCooldownProgress(AddonItems.MILITARY_KNIFE, tickCounter.getTickDelta(true));
                    context.drawGuiTexture(Identifier.of("wathe", "hud/knife_background"), centerX - 5, centerY + 5, 10, 7);
                    context.drawGuiTexture(Identifier.of("wathe", "hud/knife_progress"), 10, 7, 0, 0, centerX - 5, centerY + 5, (int) (progress * 10.0F), 7);
                }
            }
            if (AddonClientSettings.prophet && AddonProphet.isProphet(player) && state.prophetSpectateTicks > 0) {
                int width = context.getScaledWindowWidth();
                int height = context.getScaledWindowHeight();
                context.fill(0, 0, width, height, 0x66101822);
                context.fillGradient(0, 0, width, height / 3, 0xAA0A0F16, 0x00101822);
                context.fillGradient(0, height - height / 3, width, height, 0x00101822, 0xAA0A0F16);
            }
            if (game.isRole(player, AddonRoles.ROBOT) && GameFunctions.isPlayerPlayingAndAlive(player)) {
                context.drawGuiTexture(AddonRobot.HUD_FLAG, 5, 6, 14, 17);
            }
            if (game.isRole(player, AddonRoles.SCHRODINGER_CAT) && GameFunctions.isPlayerPlayingAndAlive(player)) {
                context.drawGuiTexture(NoellesAddon.id("hud/flag_schrodinger_cat"), 5, 6, 14, 17);
            }
            if (state.holyTicks > 0) {
                Text holy = Text.translatable("hud.lansens_roles.holy", (state.holyTicks + 19) / 20);
                context.drawTextWithShadow(client.textRenderer, holy,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(holy)) / 2, 24, AddonRoles.PREACHER_COLOR);
            }
            if (AddonClientSettings.edictTicks > 0) {
                Text edict = Text.translatable("hud.lansens_roles.count.edict", (AddonClientSettings.edictTicks + 19) / 20);
                int edictY = state.holyTicks > 0 ? 36 : 24;
                context.drawTextWithShadow(client.textRenderer, edict,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(edict)) / 2, edictY, AddonRoles.COUNT_COLOR);
            }
            if (AddonClientSettings.arsonistCountdownTicks > 0) {
                Text countdown = Text.translatable("hud.lansens_roles.arsonist.countdown",
                        (AddonClientSettings.arsonistCountdownTicks + 19) / 20);
                context.drawTextWithShadow(client.textRenderer, countdown,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(countdown)) / 2,
                        context.getScaledWindowHeight() - 88, AddonRoles.ARSONIST_COLOR);
            }
            if (centerMessageTicks > 0 && centerMessage != null) {
                context.drawTextWithShadow(client.textRenderer, centerMessage,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(centerMessage)) / 2,
                        context.getScaledWindowHeight() / 2 - 20, 0xFFFFFF);
            }
            if (!GameFunctions.isPlayerAliveAndSurvival(player)) {
                return;
            }
            if (state.loverPartner != null) {
                int x = 4;
                int y = context.getScaledWindowHeight() - 22;
                int color = 0xFFFF69B4;
                Text prefix = Text.translatable("hud.lansens_roles.lover.prefix");
                context.drawTextWithShadow(client.textRenderer, prefix, x, y, color);
                x += client.textRenderer.getWidth(prefix);
                Text partnerName = Text.literal(targetName(client, state.loverPartner));
                context.drawTextWithShadow(client.textRenderer, partnerName, x, y, color);
                x += client.textRenderer.getWidth(partnerName);
                if (client.getNetworkHandler() != null) {
                    PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(state.loverPartner);
                    if (entry != null) {
                        PlayerSkinDrawer.draw(context, entry.getSkinTextures().texture(), x, y, 8);
                    }
                }
                x += 8;
                Text suffix = Text.translatable("hud.lansens_roles.lover.suffix");
                context.drawTextWithShadow(client.textRenderer, suffix, x, y, color);
            }
            if (game.isRole(player, AddonRoles.ARSONIST) && state.arsonistLighterReady) {
                Text ready = Text.translatable("hud.lansens_roles.arsonist.ready");
                context.drawTextWithShadow(client.textRenderer, ready,
                        (context.getScaledWindowWidth() - client.textRenderer.getWidth(ready)) / 2,
                        context.getScaledWindowHeight() - 59, 0xFFA500);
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
                    Text line = Text.translatable("hud.lansens_roles.ability.exhausted");
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.NEUTRAL_COLOR);
                } else {
                    Text line1 = Text.translatable(state.enabled
                            ? "hud.lansens_roles.ability.on"
                            : "hud.lansens_roles.ability.off");
                    Text line2 = Text.translatable(
                            "hud.lansens_roles.ability.hint", abilityKey.getBoundKeyLocalizedText());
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
                Text line = Text.translatable("hud.lansens_roles.soldier.boss", boss);
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.NEUTRAL_COLOR);
            } else if (AddonAttendant.isAttendant(game, player) && AddonClientSettings.attendant) {
                Text line;
                if (state.attendantCooldown > 0) {
                    line = Text.translatable("hud.lansens_roles.attendant.cooldown", (state.attendantCooldown + 19) / 20);
                } else if (PlayerShopComponent.KEY.get(player).getBalance() < AddonAttendant.COST) {
                    line = Text.translatable("hud.lansens_roles.attendant.no_money", abilityKey.getBoundKeyLocalizedText());
                } else {
                    line = Text.translatable("hud.lansens_roles.attendant.inspect", abilityKey.getBoundKeyLocalizedText());
                }
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0x6495ED);
            } else if (NoellesRolesCompat.isPathogen(player) && AddonClientSettings.pathogen) {
                if (!NoellesRolesCompat.hasValidTarget(player)) {
                    Text line = Text.translatable(state.pathogenSelfUsed
                            ? "hud.lansens_roles.pathogen.exhausted"
                            : "hud.lansens_roles.pathogen.self", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0x7FFF00);
                }
            } else if (NoellesRolesCompat.isPartyAnimal(player) && AddonClientSettings.partyAnimal) {
                int cooldown = NoellesRolesCompat.getAbilityCooldown(player);
                Text line = cooldown > 0
                        ? Text.translatable("hud.lansens_roles.party_animal.cooldown", (cooldown + 19) / 20)
                        : Text.translatable("hud.lansens_roles.party_animal.hint");
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0xFF5AC8);
            } else if (NoellesRolesCompat.isSilencer(player) && AddonClientSettings.silencer) {
                int cooldown = NoellesRolesCompat.getAbilityCooldown(player);
                Text line = cooldown > 0
                        ? Text.translatable("hud.lansens_roles.silencer.cooldown", (cooldown + 19) / 20)
                        : Text.translatable("hud.lansens_roles.silencer.hint");
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, 0xA79BD8);
            } else if (AddonProphet.isProphet(player) && AddonClientSettings.prophet) {
                int prophetColor = game.getRole(player) != null ? game.getRole(player).color() : 0xD4A237;
                Text line;
                if (state.prophetSpectateTicks > 0) {
                    line = Text.translatable("hud.lansens_roles.prophet.spectating",
                            targetName(client, state.prophetTarget), (state.prophetSpectateTicks + 19) / 20);
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, prophetColor);
                } else if (AddonProphet.getCooldown(player) > 0) {
                    line = Text.translatable("hud.lansens_roles.prophet.cooldown", (AddonProphet.getCooldown(player) + 19) / 20);
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, prophetColor);
                } else if (state.prophetMarked && state.prophetTarget != null) {
                    line = Text.translatable("hud.lansens_roles.prophet.marked", targetName(client, state.prophetTarget));
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, prophetColor);
                    Text line2 = PlayerShopComponent.KEY.get(player).getBalance() < AddonProphet.COST
                            ? Text.translatable("hud.lansens_roles.prophet.no_money")
                            : Text.translatable("hud.lansens_roles.prophet.spectate_hint", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line2, right - client.textRenderer.getWidth(line2), lineY + 10, prophetColor);
                } else {
                    line = Text.translatable("hud.lansens_roles.prophet.hint", abilityKey.getBoundKeyLocalizedText());
                    context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, prophetColor);
                }
            } else if (game.isRole(player, AddonRoles.ATHLETE)) {
                Text line;
                if (state.athleteCarried != null) {
                    line = Text.translatable("hud.lansens_roles.athlete.carrying",
                            targetName(client, state.athleteCarried), abilityKey.getBoundKeyLocalizedText());
                } else if (state.athleteCooldown > 0) {
                    line = Text.translatable("hud.lansens_roles.athlete.cooldown", (state.athleteCooldown + 19) / 20);
                } else {
                    line = Text.translatable("hud.lansens_roles.athlete.hint", abilityKey.getBoundKeyLocalizedText());
                }
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.ATHLETE_COLOR);
            } else if (game.isRole(player, AddonRoles.PREACHER)) {
                Text line;
                if (state.purifyTicks > 0) {
                    line = Text.translatable("hud.lansens_roles.purify.channeling");
                } else if (state.purifyCooldown > 0) {
                    line = Text.translatable("hud.lansens_roles.purify.cooldown", (state.purifyCooldown + 19) / 20);
                } else if (PlayerShopComponent.KEY.get(player).getBalance() < AddonPreacher.COST) {
                    line = Text.translatable("hud.lansens_roles.purify.no_money");
                } else {
                    line = Text.translatable("hud.lansens_roles.purify.hint", abilityKey.getBoundKeyLocalizedText());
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
            } else if (game.isRole(player, AddonRoles.AUXILIARY_POLICE)) {
                Text line = state.auxiliaryCooldown > 0
                        ? Text.translatable("hud.lansens_roles.auxiliary.cooldown", (state.auxiliaryCooldown + 19) / 20)
                        : Text.translatable("hud.lansens_roles.auxiliary.hint", abilityKey.getBoundKeyLocalizedText());
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.AUXILIARY_POLICE_COLOR);
            } else if (game.isRole(player, AddonRoles.ARSONIST)) {
                int cd = 0;
                ItemCooldownManager manager = player.getItemCooldownManager();
                ItemCooldownManagerAccessor accessor = (ItemCooldownManagerAccessor) manager;
                Object entry = accessor.getEntries().get(AddonItems.OIL_BARREL);
                if (entry instanceof ItemCooldownEntryAccessor entryAccessor) {
                    cd = Math.max(0, entryAccessor.getEndTick() - accessor.getTick());
                }
                Text line = cd > 0
                        ? Text.translatable("hud.lansens_roles.arsonist.cooldown", (cd + 19) / 20)
                        : Text.translatable("hud.lansens_roles.arsonist.hint");
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.ARSONIST_COLOR);
            } else if (game.isRole(player, AddonRoles.COUNT)) {
                Text line = state.countCooldown > 0
                        ? Text.translatable("hud.lansens_roles.count.cooldown", (state.countCooldown + 19) / 20)
                        : Text.translatable("hud.lansens_roles.count.hint", abilityKey.getBoundKeyLocalizedText());
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.COUNT_COLOR);
            } else if (game.isRole(player, AddonRoles.SECURITY_GUARD)) {
                Text line;
                if (state.guardControlling) {
                    line = Text.translatable("hud.lansens_roles.guard.controlling",
                            dronePrevKey.getBoundKeyLocalizedText(), droneNextKey.getBoundKeyLocalizedText());
                } else if (state.guardCooldown > 0) {
                    line = Text.translatable("hud.lansens_roles.guard.cooldown", (state.guardCooldown + 19) / 20);
                } else {
                    line = Text.translatable("hud.lansens_roles.guard.hint", abilityKey.getBoundKeyLocalizedText());
                }
                context.drawTextWithShadow(client.textRenderer, line, right - client.textRenderer.getWidth(line), lineY, AddonRoles.SECURITY_GUARD_COLOR);
            }
            if (AddonClientSettings.prophet && prophetDeathTicks > 0 && prophetDeathMessage != null) {
                int x = (context.getScaledWindowWidth() - client.textRenderer.getWidth(prophetDeathMessage)) / 2;
                int y = context.getScaledWindowHeight() * 3 / 5;
                context.drawTextWithShadow(client.textRenderer, prophetDeathMessage, x, y, 0xFFFFFFFF);
            }
        });
    }

    public static boolean isDroneControlling() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return false;
        }
        AddonAbilityStateComponent state = AddonAbilityStateComponent.KEY.get(client.player);
        return state.guardControlling && client.world.getEntityById(state.guardDroneId) instanceof DroneEntity;
    }

    private static String targetName(MinecraftClient client, UUID uuid) {
        if (client.world != null) {
            PlayerEntity target = client.world.getPlayerByUuid(uuid);
            if (target != null) {
                return target.getName().getString();
            }
        }
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(uuid);
            if (entry != null) {
                return entry.getProfile().getName();
            }
        }
        return "?";
    }

    private static int findPurifyTarget(PlayerEntity player) {
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof PlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 4.0);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof PlayerEntity target) {
            return target.getId();
        }
        return -1;
    }

    private static UUID findProphetTarget(PlayerEntity player) {
        HitResult hit = ProjectileUtil.getCollision(player,
                entity -> entity instanceof PlayerEntity target && target != player && GameFunctions.isPlayerPlayingAndAlive(target), 10.0);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof PlayerEntity target
                && player.getEyePos().distanceTo(hit.getPos()) <= 3.0) {
            return target.getUuid();
        }
        return ProphetUsePayload.NONE;
    }
}
