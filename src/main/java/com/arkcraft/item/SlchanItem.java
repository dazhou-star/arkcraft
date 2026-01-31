package com.arkcraft.item;

import com.arkcraft.skill.SlchanSkill;
import net.minecraft.world.item.Item;

public class SlchanItem extends ArkMeleeWeapon{

    public SlchanItem(Item.Properties properties) {
        super("崖心", 5, -3.44f, properties, ArkcraftItemRarity.GOLD);

        setSkill(new SlchanSkill(),
                "自动回复",
                "手动触发",
                "将目标较大力地拖拽至面前，并对其造成相当于攻击力180%的法术伤害");

        this.spMax = 4;
        this.spRegen = 1f;
    }
}
