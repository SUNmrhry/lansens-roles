package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record DroneDoorPayload(int x, int y, int z) implements CustomPayload {
    public static final Id<DroneDoorPayload> ID = new Id<>(NoellesAddon.id("drone_door"));
    public static final PacketCodec<RegistryByteBuf, DroneDoorPayload> CODEC = new PacketCodec<>() {
        @Override
        public DroneDoorPayload decode(RegistryByteBuf buf) {
            return new DroneDoorPayload(buf.readInt(), buf.readInt(), buf.readInt());
        }

        @Override
        public void encode(RegistryByteBuf buf, DroneDoorPayload value) {
            buf.writeInt(value.x());
            buf.writeInt(value.y());
            buf.writeInt(value.z());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
