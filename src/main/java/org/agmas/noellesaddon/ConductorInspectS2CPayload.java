package org.agmas.noellesaddon;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record ConductorInspectS2CPayload(ItemStack stack) implements CustomPayload {
    public static final Id<ConductorInspectS2CPayload> ID = new Id<>(NoellesAddon.id("conductor_inspect_result"));
    public static final PacketCodec<RegistryByteBuf, ConductorInspectS2CPayload> CODEC = PacketCodec.tuple(
            ItemStack.PACKET_CODEC, ConductorInspectS2CPayload::stack,
            ConductorInspectS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
