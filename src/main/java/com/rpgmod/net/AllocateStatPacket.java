package com.rpgmod.net;

import com.rpgmod.data.AttributeApplier;
import com.rpgmod.data.RpgData;
import com.rpgmod.data.Stat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record AllocateStatPacket(int statOrdinal) {
    public static void encode(AllocateStatPacket m, FriendlyByteBuf buf) { buf.writeVarInt(m.statOrdinal); }
    public static AllocateStatPacket decode(FriendlyByteBuf buf) { return new AllocateStatPacket(buf.readVarInt()); }

    public static void handle(AllocateStatPacket m, CustomPayloadEvent.Context ctx) {
        ServerPlayer p = ctx.getSender();
        if (p == null || m.statOrdinal < 0 || m.statOrdinal >= Stat.values().length) return;
        RpgData d = RpgData.of(p);
        if (d.points() <= 0) return;
        Stat s = Stat.values()[m.statOrdinal];
        d.setAlloc(s, d.alloc(s) + 1);
        d.setPoints(d.points() - 1);
        AttributeApplier.apply(p);
        Network.sendTo(p, new SyncDataPacket(d.tag().copy()));
    }
}
