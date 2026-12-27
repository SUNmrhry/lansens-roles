package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record ConductorInspectPayload(int targetId) implements CustomPayload {
    public static final Id<ConductorInspectPayload> ID = new Id<>(NoellesAddon.id("conductor_inspect"));
    public static final PacketCodec<RegistryByteBuf, ConductorInspectPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ConductorInspectPayload::targetId,
            ConductorInspectPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
