package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record WorldSettingsS2CPayload(boolean jester, boolean pathogen, boolean attendant, boolean partyAnimal, boolean silencer, boolean prophet, boolean arsonistKey) implements CustomPayload {
    public static final Id<WorldSettingsS2CPayload> ID = new Id<>(NoellesAddon.id("world_settings"));
    public static final PacketCodec<RegistryByteBuf, WorldSettingsS2CPayload> CODEC = new PacketCodec<>() {
        @Override
        public WorldSettingsS2CPayload decode(RegistryByteBuf buf) {
            return new WorldSettingsS2CPayload(buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
        }

        @Override
        public void encode(RegistryByteBuf buf, WorldSettingsS2CPayload value) {
            buf.writeBoolean(value.jester());
            buf.writeBoolean(value.pathogen());
            buf.writeBoolean(value.attendant());
            buf.writeBoolean(value.partyAnimal());
            buf.writeBoolean(value.silencer());
            buf.writeBoolean(value.prophet());
            buf.writeBoolean(value.arsonistKey());
        }
    };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
