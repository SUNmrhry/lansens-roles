package org.agmas.noellesaddon;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record AbilityTogglePayload() implements CustomPayload {
    public static final Id<AbilityTogglePayload> ID = new Id<>(NoellesAddon.id("ability_toggle"));
    public static final PacketCodec<ByteBuf, AbilityTogglePayload> CODEC = PacketCodec.unit(new AbilityTogglePayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
