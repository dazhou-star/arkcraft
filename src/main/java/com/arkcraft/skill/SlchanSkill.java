package com.arkcraft.skill;

import com.arkcraft.util.PullManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import java.util.List;

public class SlchanSkill extends ArkSkill {

    public SlchanSkill() {
        super(
                "锁链勾爪",
                4,
                20,  // 持续时间20 tick，可短暂拉动
                ArkSkillTriggerType.MANUAL,
                "将目标较大力地拉至玩家面前，并造成相当于攻击力180%的法术伤害"
        );
    }

    @Override
    public boolean onStart(Player player, Level level, SkillContext ctx) {
        if (level.isClientSide()) return false;
        if (!(level instanceof ServerLevel serverLevel)) return false;

        double range = 6.0;
        Vec3 eyePos = player.getEyePosition();
        Vec3 lookVec = player.getLookAngle();
        Vec3 endPos = eyePos.add(lookVec.scale(range));

        var hitResult = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                level,
                player,
                eyePos,
                endPos,
                player.getBoundingBox().expandTowards(lookVec.scale(range)).inflate(1.0),
                entity -> entity instanceof LivingEntity && entity != player
        );

        if (hitResult == null) return false;
        LivingEntity target = (LivingEntity) hitResult.getEntity();

        PullManager.startPull(player, target, 20, 0.2);

        float damage = player.getAttackStrengthScale(0.5f) * 1.8f;
        DamageSource damageSource = player.damageSources().indirectMagic(player, target);
        target.hurt(damageSource, damage);

        serverLevel.sendParticles(ParticleTypes.ENCHANT,
                target.getX(), target.getY() + 1, target.getZ(),
                10, 0.3, 0.3, 0.3, 0.05);
        return true;
    }

    @Override
    public void onTick(Player player, Level level, SkillContext ctx, int remainingTicks) { }
    @Override
    public void onEnd(Player player, Level level, SkillContext ctx) { }
}
