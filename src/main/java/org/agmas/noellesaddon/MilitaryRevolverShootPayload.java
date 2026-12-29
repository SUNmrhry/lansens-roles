package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record MilitaryRevolverShootPayload(int targetId) implements CustomPayload {
    public static final Id<MilitaryRevolverShootPayload> ID = new Id<>(NoellesAddon.id("military_revolver_shoot"));
    public static final PacketCodec<RegistryByteBuf, MilitaryRevolverShootPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, MilitaryRevolverShootPayload::targetId, MilitaryRevolverShootPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
