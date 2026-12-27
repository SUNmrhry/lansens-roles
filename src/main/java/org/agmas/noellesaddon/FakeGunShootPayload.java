package org.agmas.noellesaddon;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record FakeGunShootPayload() implements CustomPayload {
    public static final Id<FakeGunShootPayload> ID = new Id<>(NoellesAddon.id("fake_gun_shoot"));
    public static final PacketCodec<ByteBuf, FakeGunShootPayload> CODEC = PacketCodec.unit(new FakeGunShootPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
