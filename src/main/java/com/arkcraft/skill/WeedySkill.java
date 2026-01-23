package com.arkcraft.skill;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.Level;

import java.util.List;

public class WeedySkill extends ArkSkill {

    public WeedySkill() {
        super(
                "液氮大炮",
                33,
                25,
                ArkSkillTriggerType.MANUAL,
                "立即发射一个压缩液氮炮，造成相当于攻击力350%的群体法术伤害并将敌人大力地推开"
        );
    }

    @Override
    public boolean onStart(Player player, Level level, SkillContext ctx) {
        if (level.isClientSide()) return false;
        if (!(level instanceof ServerLevel serverLevel)) return false;

        double radius = 5.0;
        float damageMultiplier = 3.5f;

        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                e -> e != player && e.isAlive()
        );

        if (targets.isEmpty()) return false;

        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        float attackDamage = attr != null ? (float) attr.getValue() : 1.0f;

        for (LivingEntity target : targets) {
            float damage = attackDamage * damageMultiplier;
            DamageSource damageSource = player.damageSources().indirectMagic(player, target);
            target.hurt(damageSource, damage);

            double dx = target.getX() - player.getX();
            double dz = target.getZ() - player.getZ();
            double distance = Math.max(Math.sqrt(dx * dx + dz * dz), 0.1);
            double knockback = 1.5;
            target.push(dx / distance * knockback, 0.5, dz / distance * knockback);

            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                    target.getX(), target.getY() + 1, target.getZ(),
                    10, 0.3, 0.3, 0.3, 0.05);
        }
        return true;
    }

    @Override
    public void onTick(Player player, Level level, SkillContext ctx, int remainingTicks) { }
    @Override
    public void onEnd(Player player, Level level, SkillContext ctx) { }
}
