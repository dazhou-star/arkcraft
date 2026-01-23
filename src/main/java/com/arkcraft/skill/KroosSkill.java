package com.arkcraft.skill;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class KroosSkill extends ArkSkill {

    public KroosSkill() {
        super(
                "二连射·自动",
                4,
                10,
                ArkSkillTriggerType.AUTO,
                "下次攻击时连续射击2次，每次造成攻击力140%的远程物理伤害"
        );
    }

    @Override
    public boolean onStart(Player player, Level level, SkillContext ctx) {
        // 可在这里触发自动攻击逻辑
        return true;
    }

    @Override
    public void onTick(Player player, Level level, SkillContext ctx, int remainingTicks) { }

    @Override
    public void onEnd(Player player, Level level, SkillContext ctx) { }
}
