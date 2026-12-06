package com.rpgmod;

import com.rpgmod.data.AttributeApplier;
import com.rpgmod.data.Race;
import com.rpgmod.data.RpgData;
import com.rpgmod.net.Network;
import com.rpgmod.net.OpenRaceScreenPacket;
import com.rpgmod.net.SyncDataPacket;
import com.rpgmod.skill.Cooldowns;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ServerEvents {

    // ---- 공용 유틸 ----
    public static void sync(ServerPlayer p) {
        Network.sendTo(p, new SyncDataPacket(RpgData.of(p).tag().copy()));
    }

    public static void setRace(ServerPlayer p, Race r) {
        RpgData.of(p).setRace(r);
        AttributeApplier.apply(p);
        p.setHealth(p.getMaxHealth());
        sync(p);
        p.sendSystemMessage(Component.literal("종족이 [" + r.displayName + "](으)로 결정되었습니다."));
    }

    public static void giveXp(ServerPlayer p, int amount) {
        RpgData d = RpgData.of(p);
        int gained = d.addXp(amount);
        if (gained > 0) {
            p.sendSystemMessage(Component.literal("§e레벨 업! Lv." + d.level() + " (스탯 포인트 " + d.points() + ")"));
            AttributeApplier.apply(p);
        }
        sync(p);
    }

    // ---- 이벤트 ----
    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        AttributeApplier.apply(p);
        sync(p);
        if (RpgData.of(p).race() == null) {
            Network.sendTo(p, new OpenRaceScreenPacket());
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) Cooldowns.clear(p);
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone e) {
        // 사망 시에도 RPG 데이터 유지
        CompoundTag old = e.getOriginal().getPersistentData();
        if (old.contains(RpgData.KEY, Tag.TAG_COMPOUND)) {
            e.getEntity().getPersistentData().put(RpgData.KEY, old.getCompound(RpgData.KEY).copy());
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        AttributeApplier.apply(p);
        p.setHealth(p.getMaxHealth());
        sync(p);
        if (RpgData.of(p).race() == null) Network.sendTo(p, new OpenRaceScreenPacket());
    }

    @SubscribeEvent
    public void onKill(LivingDeathEvent e) {
        if (e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() instanceof Enemy) {
            int xp = Math.max(1, Math.round(e.getEntity().getMaxHealth() / 2f));
            giveXp(p, xp);
        }
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent e) {
        // 엘프 패시브: 활/석궁 추가 피해 +2
        if (e.getSource().getDirectEntity() instanceof AbstractArrow
                && e.getSource().getEntity() instanceof ServerPlayer p
                && RpgData.of(p).race() == Race.ELF) {
            e.setAmount(e.getAmount() + 2f);
        }
        // TODO: 종족 패시브(피해 감소 등)는 여기서 공통 파이프라인으로 확장
    }
}
