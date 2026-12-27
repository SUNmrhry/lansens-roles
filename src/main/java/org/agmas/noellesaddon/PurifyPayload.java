package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record PurifyPayload(int targetId) implements CustomPayload {
    public static final Id<PurifyPayload> ID = new Id<>(NoellesAddon.id("purify"));
    public static final PacketCodec<RegistryByteBuf, PurifyPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, PurifyPayload::targetId,
            PurifyPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
