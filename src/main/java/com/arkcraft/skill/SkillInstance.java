package com.arkcraft.skill;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 技能实例：负责持续时间与 tick
 */
public class SkillInstance {

    private final ArkSkill skill;
    private final SkillContext context;
    private int remainingTicks;

    public SkillInstance(ArkSkill skill, SkillContext context) {
        this.skill = skill;
        this.context = context;
        this.remainingTicks = skill.getDuration();
    }

    public boolean start(Player player, Level level) {
        return skill.onStart(player, level, context);
    }

    public void tick(Player player, Level level) {
        skill.onTick(player, level, context, remainingTicks);
        remainingTicks--;
    }

    public int getDurationTicks() {
        return skill.getDuration();
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public boolean isFinished() {
        return remainingTicks <= 0;
    }

    public void end(Player player, Level level) {
        skill.onEnd(player, level, context);
    }

    public ArkSkill getSkill() {
        return skill;
    }
}
