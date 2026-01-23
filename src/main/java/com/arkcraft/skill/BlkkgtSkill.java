package com.arkcraft.skill;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 归于宁静技能（持续技能版本）
 */
public class BlkkgtSkill extends ArkSkill {

    private static final int TOTAL_SLASHES = 10;      // 总斩击次数
    private static final int MAX_HIT_PER_SLASH = 6;   // 每次最多击中6名敌人

    public BlkkgtSkill() {
        super(
                "归于宁静",  // 技能名
                30,          // 技力消耗
                80,          // 持续时间 tick 数
                ArkSkillTriggerType.MANUAL,  // 技能触发方式
                "自身获得无敌，连续发动10次斩击，每次斩击对最多6名敌人造成相当于攻击力235%的物理伤害，并将敌人拖拽至自身中心，最后一次斩击造成相当于攻击力330%的物理伤害"
        );
    }

    /**
     * 技能开始时调用，返回 false 则技能无法触发
     */
    @Override
    public boolean onStart(Player player, Level level, SkillContext ctx) {
        if (level.isClientSide()) return false;

        // 检查范围内是否有目标
        if (!hasTargets(player, level, 5.0)) return false;

        // 初始化斩击计数
        ctx.setExtra("slashIndex", 0);
        return true;
    }

    /**
     * 每 tick 调用
     */
    @Override
    public void onTick(Player player, Level level, SkillContext ctx, int remainingTicks) {
        if (!(level instanceof ServerLevel server)) return;

        int slashIndex = ctx.getExtraInt("slashIndex");

        // 每 6 tick (~0.3s) 进行一次伤害斩击
        if (slashIndex < TOTAL_SLASHES && remainingTicks % 6 == 0) {
            doSlash(player, server, slashIndex);
            ctx.setExtra("slashIndex", slashIndex + 1);
        }

        // 粒子效果
        server.sendParticles(ParticleTypes.SWEEP_ATTACK,
                player.getX(), player.getY() + 1, player.getZ(),
                5, 0.3, 0.3, 0.3, 0.05);
    }

    /**
     * 技能结束时调用
     */
    @Override
    public void onEnd(Player player, Level level, SkillContext ctx) {
        // 可清理状态，例如无敌buff
    }

    /**
     * 实际执行一次斩击伤害
     */
    private void doSlash(Player player, ServerLevel serverLevel, int index) {
        Level level = serverLevel;

        // 范围 AABB，半径 5，高度 4
        AABB box = new AABB(player.getX() - 5, player.getY() - 2, player.getZ() - 5,
                player.getX() + 5, player.getY() + 2, player.getZ() + 5);

        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player);
        int hit = 0;

        for (LivingEntity target : targets) {
            if (hit >= MAX_HIT_PER_SLASH) break;

            Vec3 dir = new Vec3(player.getX() - target.getX(), 0, player.getZ() - target.getZ()).normalize();

            // 技能伤害
            float damage = (index < TOTAL_SLASHES - 1)
                    ? player.getAttackStrengthScale(1.0f) * 2.35f
                    : player.getAttackStrengthScale(1.0f) * 3.3f;

            DamageSource damageSource = player.damageSources().playerAttack(player);
            target.hurt(damageSource, damage);

            // 拉敌人，前9次中等力度，最后一次较大力度
            float knockbackStrength = (index < TOTAL_SLASHES - 1) ? 0.5f : 1.0f;
            target.push(dir.x * knockbackStrength, 0, dir.z * knockbackStrength);

            hit++;
        }
    }


}
