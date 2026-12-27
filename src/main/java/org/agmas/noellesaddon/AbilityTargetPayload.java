package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Uuids;
import java.util.UUID;

public record AbilityTargetPayload(UUID targetUuid) implements CustomPayload {
    public static final Id<AbilityTargetPayload> ID = new Id<>(NoellesAddon.id("ability_target"));
    public static final PacketCodec<RegistryByteBuf, AbilityTargetPayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, AbilityTargetPayload::targetUuid,
            AbilityTargetPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
