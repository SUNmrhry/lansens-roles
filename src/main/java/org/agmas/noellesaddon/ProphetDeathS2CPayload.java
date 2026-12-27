package org.agmas.noellesaddon;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ProphetDeathS2CPayload(String victimName, String killerRoleKey, int killerColor) implements CustomPayload {
    public static final CustomPayload.Id<ProphetDeathS2CPayload> ID = new CustomPayload.Id<>(Identifier.of(NoellesAddon.MOD_ID, "prophet_death"));
    public static final PacketCodec<RegistryByteBuf, ProphetDeathS2CPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, ProphetDeathS2CPayload::victimName,
            PacketCodecs.STRING, ProphetDeathS2CPayload::killerRoleKey,
            PacketCodecs.INTEGER, ProphetDeathS2CPayload::killerColor,
            ProphetDeathS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
