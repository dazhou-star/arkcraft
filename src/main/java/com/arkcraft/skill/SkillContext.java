package com.arkcraft.skill;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * 技能上下文：保存施法者 / 目标 / 参数
 */
public class SkillContext {

    private LivingEntity target;      // 技能目标
    private LivingEntity caster;      // 技能施法者
    private ItemStack weapon;         // 使用的武器
    private Level level;              // 所在世界

    private final Map<String, Integer> extraInt = new HashMap<>();

    // target
    public LivingEntity getTarget() { return target; }
    public void setTarget(LivingEntity target) { this.target = target; }

    // caster
    public LivingEntity getCaster() { return caster; }
    public void setCaster(LivingEntity caster) { this.caster = caster; }

    // weapon
    public ItemStack getWeapon() { return weapon; }
    public void setWeapon(ItemStack weapon) { this.weapon = weapon; }

    // level
    public Level getLevel() { return level; }
    public void setLevel(Level level) { this.level = level; }

    // 额外整数参数
    public void setExtra(String key, int value) { extraInt.put(key, value); }
    public int getExtraInt(String key) { return extraInt.getOrDefault(key, 0); }
}
