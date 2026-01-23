package com.arkcraft.item;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public enum ArkcraftItemRarity {
    GRAY(0, 0xaaaaaa),      // 0 灰
    GREEN(1, 0xe3ec3d),     // 1 绿
    BLUE(2, 0x06b6fb),      // 2 蓝
    PURPLE(3, 0xd7c6d7),    // 3 紫
    GOLD(4, 0xfecd08),      // 4 金
    RAINBOW(5, 0xFF55FF);   // 5 彩，可以用渐变或亮紫粉色代替

    private final int level;
    private final int color;

    ArkcraftItemRarity(int level, int color) {
        this.level = level;
        this.color = color;
    }

    public int getLevel() {
        return level;
    }

    public int getColor() {
        return color;
    }

    public Style getStyle() {
        return Style.EMPTY.withColor(TextColor.fromRgb(color));
    }
}
