package com.arkcraft.skill;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * ArkSkill：技能定义（不保存运行状态）
 */
public abstract class ArkSkill {

    protected String name;
    protected int cost;
    protected int duration;           // 持续时间（tick）
    protected ArkSkillTriggerType triggerType;
    protected String description;

    public ArkSkill(String name, int cost, int duration, ArkSkillTriggerType triggerType, String description) {
        this.name = name;
        this.cost = cost;
        this.duration = duration;
        this.triggerType = triggerType;
        this.description = description;
    }


    // 原有属性和方法...
    /**
     * 检查技能范围内是否有有效目标
     * @param player 释放技能的玩家
     * @param level 世界
     * @param range 范围半径
     * @return true = 有目标可以触发技能
     */
    protected boolean hasTargets(Player player, Level level, double range) {
        AABB box = new AABB(
                player.getX() - range, player.getY() - 2, player.getZ() - range,
                player.getX() + range, player.getY() + 2, player.getZ() + range
        );
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive());
        return !targets.isEmpty();
    }


    /** 技能开始（只调用一次） */
    public boolean onStart(Player player, Level level, SkillContext ctx) {
        return true;
    }

    /** 技能持续（每 tick） */
    public void onTick(Player player, Level level, SkillContext ctx, int remainingTicks) {}

    /** 技能结束（只调用一次） */
    public void onEnd(Player player, Level level, SkillContext ctx) {}

    // Getter
    public String getName() { return name; }
    public int getCost() { return cost; }
    public int getDuration() { return duration; }
    public ArkSkillTriggerType getTriggerType() { return triggerType; }
    public String getDescription() { return description; }
}
