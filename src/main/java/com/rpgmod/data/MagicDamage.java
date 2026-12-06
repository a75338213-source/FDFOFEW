package com.rpgmod.data;

import net.minecraft.server.level.ServerPlayer;

/** 공통 마법 피해 계산. 종족/장비/마법석 보정은 여기에 모읍니다. */
public final class MagicDamage {
    private MagicDamage() {}

    public static float calc(ServerPlayer p, double base, boolean nature) {
        RpgData d = RpgData.of(p);
        double intel = Stats.total(d, p, Stat.INT);
        double v = base;
        if (nature && d.race() == Race.ELF) v += 3; // 엘프: 자연 공격 마법 피해 +3
        v *= 1.0 + intel * Formulas.MAGIC_PER_INT;
        // TODO: 하이 엘프(+35%), 드래곤킨, 미스릴 세트 등 "가하는 마법 피해" 보정
        return (float) v;
    }
}
