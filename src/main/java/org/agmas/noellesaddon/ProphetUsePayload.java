package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import java.util.UUID;

public record ProphetUsePayload(UUID targetUuid) implements CustomPayload {
    public static final Id<ProphetUsePayload> ID = new Id<>(NoellesAddon.id("prophet_use"));
    public static final PacketCodec<RegistryByteBuf, ProphetUsePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, ProphetUsePayload::targetUuid,
            ProphetUsePayload::new
    );

    public static final UUID NONE = new UUID(0L, 0L);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
