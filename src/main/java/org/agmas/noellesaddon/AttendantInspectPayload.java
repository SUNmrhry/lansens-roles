package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record AttendantInspectPayload(int targetId) implements CustomPayload {
    public static final Id<AttendantInspectPayload> ID = new Id<>(NoellesAddon.id("attendant_inspect"));
    public static final PacketCodec<RegistryByteBuf, AttendantInspectPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, AttendantInspectPayload::targetId,
            AttendantInspectPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
