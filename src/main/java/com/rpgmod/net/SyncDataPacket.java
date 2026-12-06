package com.rpgmod.net;

import com.rpgmod.client.ClientHooks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record SyncDataPacket(CompoundTag tag) {
    public static void encode(SyncDataPacket m, FriendlyByteBuf buf) { buf.writeNbt(m.tag); }
    public static SyncDataPacket decode(FriendlyByteBuf buf) {
        CompoundTag t = buf.readNbt();
        return new SyncDataPacket(t == null ? new CompoundTag() : t);
    }
    public static void handle(SyncDataPacket m, CustomPayloadEvent.Context ctx) { ClientHooks.sync(m.tag); }
}
