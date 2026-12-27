package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.screen.ingame.LimitedInventoryScreen;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.agmas.noellesaddon.client.AbilityTargetWidget;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mixin(LimitedInventoryScreen.class)
public abstract class AbilityTargetScreenMixin {
    @Shadow
    @Final
    public ClientPlayerEntity player;
    @Shadow
    protected int width;
    @Shadow
    protected int height;

    @Invoker("addDrawableChild")
    protected abstract <T extends Element & Drawable & Selectable> T noellesaddon$addDrawableChild(T element);

    @Inject(method = "init()V", at = @At("HEAD"))
    private void noellesaddon$addAbilityTargets(CallbackInfo ci) {
        boolean silencer = NoellesRolesCompat.isSilencer(this.player) && AddonClientSettings.silencer;
        boolean partyAnimal = NoellesRolesCompat.isPartyAnimal(this.player) && AddonClientSettings.partyAnimal;
        if (!silencer && !partyAnimal) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.getNetworkHandler() == null) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(client.world);
        List<UUID> targets = new ArrayList<>();
        for (UUID uuid : game.getAllPlayers()) {
            if (uuid.equals(this.player.getUuid())) {
                continue;
            }
            PlayerEntity target = client.world.getPlayerByUuid(uuid);
            if (target == null || !GameFunctions.isPlayerPlayingAndAlive(target)) {
                continue;
            }
            if (client.getNetworkHandler().getPlayerListEntry(uuid) == null) {
                continue;
            }
            targets.add(uuid);
        }
        int total = targets.size();
        for (int i = 0; i < total; i++) {
            UUID uuid = targets.get(i);
            PlayerEntity target = client.world.getPlayerByUuid(uuid);
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(uuid);
            if (target == null || entry == null) {
                continue;
            }
            int x = calculateGridX(this.width, total, i);
            int y = calculateGridY(this.height, total, i);
            AbilityTargetWidget widget = new AbilityTargetWidget(x, y, uuid, target.getId(), entry.getDisplayName());
            this.noellesaddon$addDrawableChild(widget);
        }
    }

    private static int calculateGridX(int screenWidth, int totalCount, int index) {
        int row = index / 12;
        int col = index % 12;
        int countInRow = Math.min(totalCount - row * 12, 12);
        return screenWidth / 2 - countInRow * 36 / 2 + 9 + col * 36;
    }

    private static int calculateGridY(int screenHeight, int totalCount, int index) {
        int totalRows = (totalCount + 12 - 1) / 12;
        int row = index / 12;
        int baseY = (screenHeight - 32) / 2 + 90 - (totalRows - 1) * 36 / 2;
        return baseY + row * 36;
    }
}
