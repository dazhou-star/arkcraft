package com.arkcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ArkcraftItem extends Item {

    private final ArkcraftItemCategory category;
    protected final ArkcraftItemRarity rarity;

    public ArkcraftItem(Properties properties, ArkcraftItemCategory category, ArkcraftItemRarity rarity) {
        super(properties);
        this.category = category;
        this.rarity = rarity;
    }

    public ArkcraftItemCategory getCategory() {
        return category;
    }

    public ArkcraftItemRarity getRarity() {
        return rarity;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {

        if (Screen.hasShiftDown()) {
            tooltip.add(category.getTranslated());
        } else {
            tooltip.add(Component.literal("按下 [Shift] 查看属性").withStyle(ChatFormatting.GRAY));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(super.getName(stack).getString())
                .setStyle(rarity.getStyle());
    }
}
