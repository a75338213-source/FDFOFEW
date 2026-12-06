package com.rpgmod.data;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

/** 플레이어 persistentData 안에 저장되는 RPG 데이터 래퍼 (서버/클라 공용). */
public final class RpgData {
    public static final String KEY = "rpgmod_data";
    private final CompoundTag t;

    public RpgData(CompoundTag t) {
        this.t = t;
    }

    public static RpgData of(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY, Tag.TAG_COMPOUND)) root.put(KEY, new CompoundTag());
        return new RpgData(root.getCompound(KEY));
    }

    public CompoundTag tag() { return t; }

    @Nullable
    public Race race() { return Race.byId(t.getString("race")); }
    public void setRace(Race r) { t.putString("race", r.id); }

    public int level() { return Math.max(1, t.getInt("level")); }
    public int xp() { return t.getInt("xp"); }
    public int points() { return t.getInt("points"); }
    public void setPoints(int v) { t.putInt("points", v); }

    public int alloc(Stat s) { return t.getInt("alloc_" + s.key); }
    public void setAlloc(Stat s, int v) { t.putInt("alloc_" + s.key, v); }

    public int xpNeeded() { return Formulas.xpNeeded(level()); }

    /** 경험치 추가. 오른 레벨 수 반환. */
    public int addXp(int amount) {
        int gained = 0;
        int lv = level();
        int xp = xp() + amount;
        while (lv < Formulas.MAX_LEVEL && xp >= Formulas.xpNeeded(lv)) {
            xp -= Formulas.xpNeeded(lv);
            lv++;
            gained++;
        }
        if (lv >= Formulas.MAX_LEVEL) xp = 0;
        t.putInt("level", lv);
        t.putInt("xp", xp);
        setPoints(points() + gained * Formulas.STAT_POINTS_PER_LEVEL);
        return gained;
    }
}
