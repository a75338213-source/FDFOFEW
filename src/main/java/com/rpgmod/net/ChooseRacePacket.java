package com.rpgmod.net;

import com.rpgmod.ServerEvents;
import com.rpgmod.data.Race;
import com.rpgmod.data.RpgData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** 종족 선택 (서버에서 검증/처리). "beast"면 서버가 고양이/황소를 무작위로 결정. */
public record ChooseRacePacket(String raceId) {
    public static void encode(ChooseRacePacket m, FriendlyByteBuf buf) { buf.writeUtf(m.raceId, 32); }
    public static ChooseRacePacket decode(FriendlyByteBuf buf) { return new ChooseRacePacket(buf.readUtf(32)); }

    public static void handle(ChooseRacePacket m, CustomPayloadEvent.Context ctx) {
        ServerPlayer p = ctx.getSender();
        if (p == null) return;
        RpgData d = RpgData.of(p);
        if (d.race() != null) {
            p.sendSystemMessage(Component.literal("이미 종족을 선택했습니다."));
            return;
        }
        Race r;
        if (m.raceId.equals("beast")) {
            r = p.getRandom().nextBoolean() ? Race.CAT : Race.BULL;
        } else {
            r = Race.byId(m.raceId);
        }
        if (r == null) return;
        ServerEvents.setRace(p, r);
    }
}
