package com.rpgmod.net;

import com.rpgmod.data.RpgData;
import com.rpgmod.skill.Cooldowns;
import com.rpgmod.skill.Skill;
import com.rpgmod.skill.SkillRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record CastSkillPacket(int slot) {
    public static void encode(CastSkillPacket m, FriendlyByteBuf buf) { buf.writeByte(m.slot); }
    public static CastSkillPacket decode(FriendlyByteBuf buf) { return new CastSkillPacket(buf.readByte()); }

    public static void handle(CastSkillPacket m, CustomPayloadEvent.Context ctx) {
        ServerPlayer p = ctx.getSender();
        if (p == null || m.slot < 0 || m.slot >= SkillRegistry.SLOTS) return;
        RpgData d = RpgData.of(p);
        if (d.race() == null) return;

        Skill s = SkillRegistry.get(d.race(), m.slot);
        if (s == null) {
            p.displayClientMessage(Component.literal("이 슬롯에 사용할 수 있는 스킬이 없습니다."), true);
            return;
        }
        long now = p.level().getGameTime();
        long[] end = Cooldowns.get(p);
        if (now < end[m.slot]) {
            double sec = (end[m.slot] - now) / 20.0;
            p.displayClientMessage(Component.literal(String.format("%s 재사용 대기 중 (%.1f초)", s.name(), sec)), true);
            return;
        }
        if (s.cast(p)) {
            end[m.slot] = now + s.cooldownTicks();
            Network.sendTo(p, new CooldownPacket(m.slot, s.cooldownTicks()));
            p.displayClientMessage(Component.literal(s.name() + " 시전! (재사용 " + (s.cooldownTicks() / 20) + "초)"), true);
        }
    }
}
