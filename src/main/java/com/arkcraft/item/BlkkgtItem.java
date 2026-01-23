package com.arkcraft.item;

import com.arkcraft.skill.BlkkgtSkill;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BlkkgtItem extends ArkMeleeWeapon {

    public BlkkgtItem(Item.Properties properties) {
        super("锏", 4, -3.23f, properties, ArkcraftItemRarity.RAINBOW);

        addTalent("普通攻击连续造成两次伤害");
        addTalent("10%几率攻击力提升至170%并使目标战栗5秒");
        addTalent("攻击战栗目标时无视目标25%防御力");

        setSkill(new BlkkgtSkill(),
                "自动回复",
                "手动触发",
                "自身获得无敌总计10次斩击，每次对最多6名敌人造成攻击力235%物理伤害，" +
                        "天赋触发率100%，并将敌人拖拽至自身中心，最后一次造成330%伤害并将敌人更大力拖拽");

        this.spMax = 30;
        this.spRegen = 1f;
    }

    // 不在这里处理攻击逻辑，交给事件
}
