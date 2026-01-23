package com.arkcraft.skill;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 每个玩家只允许一个主动技能
 */
public class PlayerSkillManager {

    private static final Map<Player, SkillInstance> ACTIVE_SKILLS = new WeakHashMap<>();

    public static SkillInstance getActiveSkill(Player player) {
        return ACTIVE_SKILLS.get(player);
    }

    public static boolean startSkill(Player player, ArkSkill skill, SkillContext ctx) {
        SkillInstance instance = new SkillInstance(skill, ctx);
        if (instance.start(player, player.level())){
            ACTIVE_SKILLS.put(player, instance);
            return true;
        }
        return false;
    }

    public static void tick(Player player) {
        SkillInstance inst = ACTIVE_SKILLS.get(player);
        if (inst == null) return;

        inst.tick(player, player.level());

        if (inst.isFinished()) {
            inst.end(player, player.level());
            ACTIVE_SKILLS.remove(player);
        }
    }
}
