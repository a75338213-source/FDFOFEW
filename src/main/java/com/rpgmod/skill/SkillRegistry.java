package com.rpgmod.skill;

import com.rpgmod.data.Race;
import javax.annotation.Nullable;

/** 종족별 스킬 슬롯 (0 = 키1, 1 = 키2). 새 종족 스킬은 여기에 연결하세요. */
public final class SkillRegistry {
    private SkillRegistry() {}

    public static final int SLOTS = 2;

    @Nullable
    public static Skill get(@Nullable Race race, int slot) {
        if (race == Race.ELF) {
            return slot == 0 ? ElfSkills.NATURE_ATTACK : slot == 1 ? ElfSkills.NATURE_BUFF : null;
        }
        return null;
    }
}
