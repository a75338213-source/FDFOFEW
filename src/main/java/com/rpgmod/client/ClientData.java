package com.rpgmod.client;

import com.rpgmod.data.RpgData;
import com.rpgmod.skill.SkillRegistry;
import net.minecraft.nbt.CompoundTag;

public final class ClientData {
    private ClientData() {}

    private static CompoundTag tag = new CompoundTag();
    public static int version = 0;
    public static final long[] cdEnd = new long[SkillRegistry.SLOTS];
    public static final int[] cdTotal = new int[SkillRegistry.SLOTS];

    public static void set(CompoundTag t) { tag = t; version++; }
    public static RpgData data() { return new RpgData(tag); }
}
