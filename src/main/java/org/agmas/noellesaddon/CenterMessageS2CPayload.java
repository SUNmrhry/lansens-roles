package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record CenterMessageS2CPayload(String translationKey) implements CustomPayload {
    public static final Id<CenterMessageS2CPayload> ID = new Id<>(NoellesAddon.id("center_message"));
    public static final PacketCodec<RegistryByteBuf, CenterMessageS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, CenterMessageS2CPayload::translationKey,
            CenterMessageS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
