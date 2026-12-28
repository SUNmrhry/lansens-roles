package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record ArsonistCountdownS2CPayload(int ticks) implements CustomPayload {
    public static final Id<ArsonistCountdownS2CPayload> ID = new Id<>(NoellesAddon.id("arsonist_countdown"));
    public static final PacketCodec<RegistryByteBuf, ArsonistCountdownS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, ArsonistCountdownS2CPayload::ticks,
            ArsonistCountdownS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
