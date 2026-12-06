package com.rpgmod.skill;

import net.minecraft.server.level.ServerPlayer;

public interface Skill {
    String name();
    int cooldownTicks();
    /** 성공적으로 시전했으면 true (true일 때만 쿨타임 시작). */
    boolean cast(ServerPlayer player);
}
