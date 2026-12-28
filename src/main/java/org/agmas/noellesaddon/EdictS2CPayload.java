package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record EdictS2CPayload(int ticks) implements CustomPayload {
    public static final Id<EdictS2CPayload> ID = new Id<>(NoellesAddon.id("edict"));
    public static final PacketCodec<RegistryByteBuf, EdictS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, EdictS2CPayload::ticks,
            EdictS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
