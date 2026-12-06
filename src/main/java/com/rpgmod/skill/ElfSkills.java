package com.rpgmod.skill;

import com.rpgmod.data.Formulas;
import com.rpgmod.data.MagicDamage;
import com.rpgmod.effect.ModEffects;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ElfSkills {
    private ElfSkills() {}

    private static final double RANGE = 8.0;

    /** 엘프 액티브 1: 전방 최대 3명, 피해 5 + 0.5 * (스킬레벨-1) */
    public static final Skill NATURE_ATTACK = new Skill() {
        public String name() { return "자연 공격"; }
        public int cooldownTicks() { return 20 * 8; } // 기획서에 쿨타임 없음 → 임시 8초

        public boolean cast(ServerPlayer p) {
            ServerLevel level = (ServerLevel) p.level();
            Vec3 eye = p.getEyePosition();
            Vec3 look = p.getLookAngle();
            AABB box = p.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.5);

            List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, e ->
                    e instanceof Enemy && e.isAlive() && e != p
                            && eye.distanceTo(e.getEyePosition()) <= RANGE
                            && look.dot(e.getEyePosition().subtract(eye).normalize()) > 0.6);
            targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(p)));
            if (targets.size() > 3) targets = targets.subList(0, 3);

            if (targets.isEmpty()) {
                p.displayClientMessage(Component.literal("전방에 대상이 없습니다."), true);
                return false;
            }

            float dmg = MagicDamage.calc(p, 5 + 0.5 * (Formulas.SKILL_LEVEL - 1), true);
            for (LivingEntity t : targets) {
                t.hurt(p.damageSources().indirectMagic(p, p), dmg);
                Vec3 to = t.getEyePosition().subtract(eye);
                int steps = (int) (to.length() / 0.5);
                Vec3 dir = to.normalize();
                for (int i = 0; i < steps; i++) {
                    Vec3 pos = eye.add(dir.scale(i * 0.5));
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y - 0.2, pos.z, 1, 0, 0, 0, 0);
                }
            }
            return true;
        }
    };

    /** 엘프 액티브 2: 10초 버프, 쿨타임 35초 */
    public static final Skill NATURE_BUFF = new Skill() {
        public String name() { return "자연 버프"; }
        public int cooldownTicks() { return 20 * 35; }

        public boolean cast(ServerPlayer p) {
            p.addEffect(new MobEffectInstance(ModEffects.natureBuff(), 20 * 10, 0));
            ((ServerLevel) p.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    p.getX(), p.getY() + 1, p.getZ(), 20, 0.5, 0.8, 0.5, 0.0);
            return true;
        }
    };
}
