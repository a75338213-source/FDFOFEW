package com.rpgmod.data;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

public enum Race {
    //          id           이름           힘 민 체 지 정   공격 방어 HP  이속%
    HUMAN      ("human",     "인간",         0, 0, 0, 0, 0,   0,   0,   0,   0),
    ELF        ("elf",       "엘프",         0, 3, 0, 4, 0,   0,   0,   0,   0),
    GOBLIN     ("goblin",    "고블린",       0, 5, 0, 0, 0,   3,   0,  -4,   0),
    ORC        ("orc",       "오크",         0, 0, 0, 0, 0,   2,   4,   6, -0.20),
    CAT        ("cat",       "수인(고양이)", 0, 3, 0, 0, 0,   3,   0,   0,   0),
    BULL       ("bull",      "수인(황소)",   0, 2, 3, 0, 0,   0,   3,   0,   0),
    REPTILIAN  ("reptilian", "파충류인",     2, 3, 0, 0, 0,   0,   1,   0,   0),
    DRAGONKIN  ("dragonkin", "드래곤킨",     0, 4, 0, 6, 4,   4,   5,   0,   0),
    GOLEM      ("golem",     "소형 인간형 골렘", 0, 0, 4, 0, 0, 0,   4,   0, -0.10),
    UNDEAD     ("undead",    "언데드",       2, 0, 3, 0, 0,   0,   0,   0,   0),
    GHOUL      ("ghoul",     "구울",         5, 4, 0, 0, 0,   0,   0,   2,   0),
    ENDERMAN   ("enderman",  "엔더맨 계열",  4, 4, 4, 0, 0,   0,   0,   0,   0),
    SHULKER    ("shulker",   "셜커 계열",    0,-6, 0, 0, 0,   0,   4,   4, -0.10),
    WEREWOLF   ("werewolf",  "늑대인간",     2, 1, 0, 0, 0,   0,   0,   2,   0),
    HIGH_ELF   ("high_elf",  "하이 엘프",    0, 0, 0, 6, 4,  -2,   2,   0,   0),
    IMP        ("imp",       "악마(임프)",   0, 5, 0, 5, 0,   0,   0,  -4,   0),
    GARGOYLE   ("gargoyle",  "악마(가고일)", 0,-3, 4, 0, 0,   0,   3,   0,   0),
    PAN        ("pan",       "판",           0, 4, 0, 0, 0,   0,   0,   1,   0);

    public final String id;
    public final String displayName;
    private final int[] stats; // STR, AGI, VIT, INT, SPI 순서
    public final double attack, armor, hp, speedPct;

    Race(String id, String name, int str, int agi, int vit, int intel, int spi,
         double attack, double armor, double hp, double speedPct) {
        this.id = id;
        this.displayName = name;
        this.stats = new int[]{str, agi, vit, intel, spi};
        this.attack = attack;
        this.armor = armor;
        this.hp = hp;
        this.speedPct = speedPct;
    }

    public int bonus(Stat s) {
        return stats[s.ordinal()];
    }

    public boolean implemented() {
        return this == HUMAN || this == ELF;
    }

    @Nullable
    public static Race byId(String id) {
        for (Race r : values()) if (r.id.equals(id)) return r;
        return null;
    }

    /** 툴팁용 기본 능력치 설명 */
    public String describe() {
        List<String> parts = new ArrayList<>();
        for (Stat s : Stat.values()) {
            if (bonus(s) != 0) parts.add(s.displayName + " " + fmt(bonus(s)));
        }
        if (attack != 0) parts.add("공격력 " + fmt(attack));
        if (armor != 0) parts.add("방어구 " + fmt(armor));
        if (hp != 0) parts.add("HP " + fmt(hp));
        if (speedPct != 0) parts.add("이동속도 " + fmt(speedPct * 100) + "%");
        String base = parts.isEmpty() ? "기본 능력치 보너스 없음" : String.join(", ", parts);
        return implemented() ? base : base + " (패시브/스킬 미구현)";
    }

    private static String fmt(double v) {
        String s = (v == Math.floor(v)) ? String.valueOf((long) v) : String.valueOf(v);
        return v > 0 ? "+" + s : s;
    }
}
