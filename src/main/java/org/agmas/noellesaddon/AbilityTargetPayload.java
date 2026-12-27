package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record AbilityTargetPayload(int targetId) implements CustomPayload {
    public static final Id<AbilityTargetPayload> ID = new Id<>(NoellesAddon.id("ability_target"));
    public static final PacketCodec<RegistryByteBuf, AbilityTargetPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, AbilityTargetPayload::targetId,
            AbilityTargetPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
