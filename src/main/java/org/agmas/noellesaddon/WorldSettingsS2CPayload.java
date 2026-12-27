package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record WorldSettingsS2CPayload(boolean jester, boolean pathogen, boolean attendant, boolean partyAnimal, boolean silencer, boolean prophet) implements CustomPayload {
    public static final Id<WorldSettingsS2CPayload> ID = new Id<>(NoellesAddon.id("world_settings"));
    public static final PacketCodec<RegistryByteBuf, WorldSettingsS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, WorldSettingsS2CPayload::jester,
            PacketCodecs.BOOL, WorldSettingsS2CPayload::pathogen,
            PacketCodecs.BOOL, WorldSettingsS2CPayload::attendant,
            PacketCodecs.BOOL, WorldSettingsS2CPayload::partyAnimal,
            PacketCodecs.BOOL, WorldSettingsS2CPayload::silencer,
            PacketCodecs.BOOL, WorldSettingsS2CPayload::prophet,
            WorldSettingsS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
