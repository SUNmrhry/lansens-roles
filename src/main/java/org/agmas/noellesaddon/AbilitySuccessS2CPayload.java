package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record AbilitySuccessS2CPayload(boolean partyAnimal, String targetName) implements CustomPayload {
    public static final Id<AbilitySuccessS2CPayload> ID = new Id<>(NoellesAddon.id("ability_success"));
    public static final PacketCodec<RegistryByteBuf, AbilitySuccessS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, AbilitySuccessS2CPayload::partyAnimal,
            PacketCodecs.STRING, AbilitySuccessS2CPayload::targetName,
            AbilitySuccessS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
