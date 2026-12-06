package com.rpgmod.net;

import com.rpgmod.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record OpenRaceScreenPacket() {
    public static void encode(OpenRaceScreenPacket m, FriendlyByteBuf buf) {}
    public static OpenRaceScreenPacket decode(FriendlyByteBuf buf) { return new OpenRaceScreenPacket(); }
    public static void handle(OpenRaceScreenPacket m, CustomPayloadEvent.Context ctx) { ClientHooks.openRaceScreen(); }
}
