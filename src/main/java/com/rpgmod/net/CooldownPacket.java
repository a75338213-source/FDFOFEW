package com.rpgmod.net;

import com.rpgmod.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record CooldownPacket(int slot, int ticks) {
    public static void encode(CooldownPacket m, FriendlyByteBuf buf) { buf.writeByte(m.slot); buf.writeVarInt(m.ticks); }
    public static CooldownPacket decode(FriendlyByteBuf buf) { return new CooldownPacket(buf.readByte(), buf.readVarInt()); }
    public static void handle(CooldownPacket m, CustomPayloadEvent.Context ctx) { ClientHooks.cooldown(m.slot, m.ticks); }
}
