package org.agmas.noellesaddon;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record AttendantInspectS2CPayload(ItemStack stack) implements CustomPayload {
    public static final Id<AttendantInspectS2CPayload> ID = new Id<>(NoellesAddon.id("attendant_inspect_result"));
    public static final PacketCodec<RegistryByteBuf, AttendantInspectS2CPayload> CODEC = PacketCodec.tuple(
            ItemStack.PACKET_CODEC, AttendantInspectS2CPayload::stack,
            AttendantInspectS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
