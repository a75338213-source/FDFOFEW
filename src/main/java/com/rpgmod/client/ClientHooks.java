package com.rpgmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

/** 패킷 핸들러에서 호출되는 클라이언트 전용 진입점. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void sync(CompoundTag tag) { ClientData.set(tag); }

    public static void openRaceScreen() {
        Minecraft.getInstance().setScreen(new RaceSelectScreen());
    }

    public static void cooldown(int slot, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || slot < 0 || slot >= ClientData.cdEnd.length) return;
        ClientData.cdEnd[slot] = mc.level.getGameTime() + ticks;
        ClientData.cdTotal[slot] = ticks;
    }
}
