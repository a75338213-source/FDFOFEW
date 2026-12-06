package com.rpgmod.data;

import com.rpgmod.RpgMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 능력치/종족 보너스를 마인크래프트 속성으로 반영 (transient 모디파이어, 접속/변경 시마다 재적용). */
public final class AttributeApplier {
    private AttributeApplier() {}

    private static final ResourceLocation ATK = RpgMod.id("rpg_attack");
    private static final ResourceLocation ARMOR = RpgMod.id("rpg_armor");
    private static final ResourceLocation HP = RpgMod.id("rpg_health");
    private static final ResourceLocation SPEED = RpgMod.id("rpg_speed");

    public static void apply(ServerPlayer p) {
        RpgData d = RpgData.of(p);
        Race r = d.race();
        double str = Stats.permanent(d, Stat.STR);
        double agi = Stats.permanent(d, Stat.AGI);
        double vit = Stats.permanent(d, Stat.VIT);

        double atk = (r == null ? 0 : r.attack) + str * Formulas.ATTACK_PER_STR;
        double armor = r == null ? 0 : r.armor;
        double hp = (r == null ? 0 : r.hp) + vit * Formulas.HP_PER_VIT;
        hp = Math.max(hp, -18); // 최대 HP 최소 2 보장
        double speed = agi * Formulas.SPEED_PER_AGI + (r == null ? 0 : r.speedPct);
        speed = Math.max(speed, -0.8);

        set(p, Attributes.ATTACK_DAMAGE, ATK, atk, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ARMOR, ARMOR, armor, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MAX_HEALTH, HP, hp, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, SPEED, speed, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void set(ServerPlayer p, Holder<Attribute> attr, ResourceLocation id, double v,
                            AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (v != 0) inst.addTransientModifier(new AttributeModifier(id, v, op));
    }
}
