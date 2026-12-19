package com.crownfall.network;

import com.crownfall.Crownfall;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Sent when the player presses the Relic key: asks the server to open the Relic slot menu. */
public record OpenRelicPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenRelicPayload> TYPE = new CustomPacketPayload.Type<>(Crownfall.id("open_relics"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenRelicPayload> CODEC = StreamCodec.unit(new OpenRelicPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
