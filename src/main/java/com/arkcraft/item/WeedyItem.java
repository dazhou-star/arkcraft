package com.arkcraft.item;

import com.arkcraft.skill.WeedySkill;
import net.minecraft.world.item.Item;

public class WeedyItem extends ArkMeleeWeapon {

    public WeedyItem(Item.Properties properties) {
        super("温蒂", 4 ,-3.17f, properties, ArkcraftItemRarity.RAINBOW);

        setSkill(new WeedySkill(),
                "自动回复",
                "手动触发",
                "立即发射一个压缩液氮炮，造成相当于攻击力350%的群体法术伤害并将敌人大力地推开");

        this.spMax = 33;
        this.spRegen =1f;
    }
}
