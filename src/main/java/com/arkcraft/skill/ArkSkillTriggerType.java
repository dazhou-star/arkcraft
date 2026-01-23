package com.arkcraft.skill;

import net.minecraft.network.chat.Component;

public enum ArkSkillTriggerType {
    AUTO("skill.arkcraft.skilltrigger.auto"),
    MANUAL("skill.arkcraft.skilltrigger.manual");

    private final String translationKey;

    ArkSkillTriggerType(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component getTranslated() {
        return Component.translatable(translationKey);
    }
}
