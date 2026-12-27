package org.agmas.noellesaddon;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record PathogenSelfInfectPayload() implements CustomPayload {
    public static final Id<PathogenSelfInfectPayload> ID = new Id<>(NoellesAddon.id("pathogen_self_infect"));
    public static final PacketCodec<ByteBuf, PathogenSelfInfectPayload> CODEC = PacketCodec.unit(new PathogenSelfInfectPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
