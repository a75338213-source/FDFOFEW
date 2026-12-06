package com.rpgmod.skill;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;

public final class Cooldowns {
    private Cooldowns() {}

    private static final Map<UUID, long[]> MAP = new HashMap<>();

    public static long[] get(ServerPlayer p) {
        return MAP.computeIfAbsent(p.getUUID(), k -> new long[SkillRegistry.SLOTS]);
    }

    public static void clear(ServerPlayer p) {
        MAP.remove(p.getUUID());
    }
}
