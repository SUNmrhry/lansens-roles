package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record DroneSwitchPayload(int direction) implements CustomPayload {
    public static final Id<DroneSwitchPayload> ID = new Id<>(NoellesAddon.id("drone_switch"));
    public static final PacketCodec<RegistryByteBuf, DroneSwitchPayload> CODEC = new PacketCodec<>() {
        @Override
        public DroneSwitchPayload decode(RegistryByteBuf buf) {
            return new DroneSwitchPayload(buf.readVarInt());
        }

        @Override
        public void encode(RegistryByteBuf buf, DroneSwitchPayload value) {
            buf.writeVarInt(value.direction());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
