package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.screen.ingame.LimitedInventoryScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.agmas.noellesaddon.NoellesRolesCompat;
import org.agmas.noellesaddon.client.AbilityTargetWidget;
import org.agmas.noellesaddon.client.AddonClientSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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

    @Inject(method = "init()V", at = @At("TAIL"))
    private void lansens_roles$addAbilityTargets(CallbackInfo ci) {
        PlayerEntity self = this.player;
        boolean silencer = NoellesRolesCompat.isSilencer(self) && AddonClientSettings.silencer;
        boolean partyAnimal = NoellesRolesCompat.isPartyAnimal(self) && AddonClientSettings.partyAnimal;
        if (!silencer && !partyAnimal) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) {
            return;
        }
        GameWorldComponent game = GameWorldComponent.KEY.get(self.getWorld());
        List<UUID> targets = new ArrayList<>();
        for (UUID uuid : game.getAllPlayers()) {
            if (uuid.equals(self.getUuid())) {
                if (!partyAnimal) {
                    continue;
                }
            } else if (game.isPlayerDead(uuid)) {
                continue;
            }
            if (client.getNetworkHandler().getPlayerListEntry(uuid) == null) {
                continue;
            }
            targets.add(uuid);
        }
        Screen screen = (Screen) (Object) this;
        ScreenAccessor accessor = (ScreenAccessor) (Object) this;
        int total = targets.size();
        for (int i = 0; i < total; i++) {
            UUID uuid = targets.get(i);
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(uuid);
            if (entry == null) {
                continue;
            }
            int x = calculateGridX(screen.width, total, i);
            int y = calculateGridY(screen.height, total, i);
            accessor.lansens_roles$addDrawableChild(new AbilityTargetWidget(x, y, uuid, Text.literal(entry.getProfile().getName())));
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
