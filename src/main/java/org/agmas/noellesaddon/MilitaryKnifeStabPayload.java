package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record MilitaryKnifeStabPayload(int targetId) implements CustomPayload {
    public static final Id<MilitaryKnifeStabPayload> ID = new Id<>(NoellesAddon.id("military_knife_stab"));
    public static final PacketCodec<RegistryByteBuf, MilitaryKnifeStabPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, MilitaryKnifeStabPayload::targetId, MilitaryKnifeStabPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
