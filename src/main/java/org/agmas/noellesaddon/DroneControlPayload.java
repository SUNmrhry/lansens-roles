package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record DroneControlPayload(boolean forward, boolean back, boolean left, boolean right, boolean up, boolean down, float yaw, float pitch) implements CustomPayload {
    public static final Id<DroneControlPayload> ID = new Id<>(NoellesAddon.id("drone_control"));
    public static final PacketCodec<RegistryByteBuf, DroneControlPayload> CODEC = new PacketCodec<>() {
        @Override
        public DroneControlPayload decode(RegistryByteBuf buf) {
            return new DroneControlPayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readFloat(), buf.readFloat());
        }

        @Override
        public void encode(RegistryByteBuf buf, DroneControlPayload value) {
            buf.writeBoolean(value.forward());
            buf.writeBoolean(value.back());
            buf.writeBoolean(value.left());
            buf.writeBoolean(value.right());
            buf.writeBoolean(value.up());
            buf.writeBoolean(value.down());
            buf.writeFloat(value.yaw());
            buf.writeFloat(value.pitch());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
