package org.agmas.noellesaddon;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import net.minecraft.server.network.ServerPlayerEntity;

public class AddonVoiceChatPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return NoellesAddon.MOD_ID;
    }

    @Override
    public void initialize(VoicechatApi api) {
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    private void onMicrophone(MicrophonePacketEvent event) {
        if (event.getSenderConnection() == null || event.getSenderConnection().getPlayer() == null) {
            return;
        }
        if (event.getSenderConnection().getPlayer().getPlayer() instanceof ServerPlayerEntity speaker
                && (AddonProphet.isSpectating(speaker) || AddonCount.isEdictActive(speaker.getServerWorld()))) {
            event.cancel();
        }
    }
}
