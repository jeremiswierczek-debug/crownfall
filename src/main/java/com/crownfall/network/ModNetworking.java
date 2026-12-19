package com.crownfall.network;

import com.crownfall.menu.RelicMenu;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetworking {
    public static void init() {
        PayloadTypeRegistry.playC2S().register(OpenRelicPayload.TYPE, OpenRelicPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(OpenRelicPayload.TYPE, (payload, context) -> RelicMenu.open(context.player()));
    }
}
