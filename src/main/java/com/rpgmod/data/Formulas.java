package com.rpgmod.data;

/** 임시 공식 모음. 밸런스는 여기서만 조정하면 됩니다. */
public final class Formulas {
    private Formulas() {}

    public static final int MAX_LEVEL = 100;
    public static final int STAT_POINTS_PER_LEVEL = 3;

    public static final double ATTACK_PER_STR = 0.2;      // 힘 1당 공격력
    public static final double SPEED_PER_AGI = 0.005;     // 민첩 1당 이동속도 배율(+0.5%)
    public static final double HP_PER_VIT = 1.0;          // 체력 스탯 1당 최대 HP
    public static final double MAGIC_PER_INT = 0.02;      // 지능 1당 마법 피해 +2%

    public static int xpNeeded(int level) {
        return 20 + (level - 1) * 10;
    }

    // 엘프 자연 버프 (스킬 레벨 1 기준 고정값. 스킬 레벨 시스템 추가 시 확장)
    public static final int SKILL_LEVEL = 1;
    public static final double NATURE_BUFF_AGI = 1.0 + 0.25 * SKILL_LEVEL;
    public static final double NATURE_BUFF_INT = 2.0 + 0.5 * SKILL_LEVEL;
    public static final double NATURE_BUFF_ATK = 1.5 + 0.4 * SKILL_LEVEL;
}
