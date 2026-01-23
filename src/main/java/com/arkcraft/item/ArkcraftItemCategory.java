package com.arkcraft.item;

import net.minecraft.network.chat.Component;

public enum ArkcraftItemCategory {
    CONSUMABLE("item.arkcraft.category.consumable"),
    WEAPON("item.arkcraft.category.weapon"),
    MATERIAL("item.arkcraft.category.material"),
    COLLECTIBLE("item.arkcraft.category.collectible"),
    FACILITY("item.arkcraft.category.facility"),
    OTHER("item.arkcraft.category.other");

    private final String translationKey;

    ArkcraftItemCategory(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component getTranslated() {
        return Component.literal("{").append(Component.translatable(translationKey).append(Component.literal("}")));
    }
}
