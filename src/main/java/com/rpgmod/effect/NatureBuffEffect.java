package com.rpgmod.effect;

import com.rpgmod.RpgMod;
import com.rpgmod.data.Formulas;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 엘프 자연 버프. 지속시간 관리는 바닐라 효과 시스템이 맡습니다. (지능 보너스는 Stats.total에서 반영) */
public class NatureBuffEffect extends MobEffect {
    public NatureBuffEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x55CC55);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, RpgMod.id("nature_atk"),
                Formulas.NATURE_BUFF_ATK, AttributeModifier.Operation.ADD_VALUE);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, RpgMod.id("nature_agi"),
                Formulas.NATURE_BUFF_AGI * Formulas.SPEED_PER_AGI,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
