package org.agmas.noellesaddon.mixin;

import dev.doctor4t.wathe.cca.GameRoundEndComponent;
import org.agmas.noellesaddon.AddonLover;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Mixin(GameRoundEndComponent.class)
public class GameRoundEndComponentMixin {
    @Shadow
    @Final
    private List<GameRoundEndComponent.RoundEndData> players;

    @Inject(method = "sync", at = @At("HEAD"))
    private void lansens_roles$loverWinFollow(CallbackInfo ci) {
        Set<UUID> winners = new HashSet<>();
        for (GameRoundEndComponent.RoundEndData data : this.players) {
            if (data.isWinner()) {
                winners.add(data.player().getId());
            }
        }
        if (winners.isEmpty()) {
            return;
        }
        for (int i = 0; i < this.players.size(); i++) {
            GameRoundEndComponent.RoundEndData data = this.players.get(i);
            if (data.isWinner()) {
                continue;
            }
            UUID partner = AddonLover.getPartner(data.player().getId());
            if (partner != null && winners.contains(partner)) {
                this.players.set(i, new GameRoundEndComponent.RoundEndData(data.player(), data.role(), data.endStatus(), true));
            }
        }
    }
}
