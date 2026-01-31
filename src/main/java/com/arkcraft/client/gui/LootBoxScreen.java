package com.arkcraft.client.gui;

import com.arkcraft.menu.LootBoxMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class LootBoxScreen extends AbstractContainerScreen<LootBoxMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/generic_54.png");

    public LootBoxScreen(LootBoxMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageHeight = 114;      // 1 行箱子 114
        this.inventoryLabelY = 38;   // 玩家背包
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // 上半部分：1 行箱子
        gfx.blit(TEXTURE, x, y+1, 0, 0, this.imageWidth, 17 + 18);
        // 下半部分：玩家背包
        gfx.blit(TEXTURE, x, y + 17 + 18 + 1, 0, 126, this.imageWidth, 96);
    }
}
