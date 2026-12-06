package com.rpgmod.data;

import com.rpgmod.effect.ModEffects;
import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;

public final class Stats {
    private Stats() {}

    /** 투자 + 종족 보너스 (속성에 영구 반영되는 값) */
    public static double permanent(RpgData d, Stat s) {
        Race r = d.race();
        return d.alloc(s) + (r == null ? 0 : r.bonus(s));
    }

    /** 임시 버프까지 포함한 유효 능력치 (서버/클라 공용) */
    public static double total(RpgData d, @Nullable Player p, Stat s) {
        double v = permanent(d, s);
        if (p != null && p.hasEffect(ModEffects.natureBuff())) {
            if (s == Stat.INT) v += Formulas.NATURE_BUFF_INT;
            if (s == Stat.AGI) v += Formulas.NATURE_BUFF_AGI;
        }
        return v;
    }
}
