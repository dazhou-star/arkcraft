package com.arkcraft.client.gui;

import com.arkcraft.Arkcraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PRTSScreen extends Screen {

    private static final Component TITLE =
            Component.literal("PRTS");

    public PRTSScreen() {
        super(TITLE);
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new PRTSScreen());
    }

    @Override
    protected void init() {

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // “开始行动”按钮
        this.addRenderableWidget(
                Button.builder(
                                Component.literal("开始行动"),
                                button -> onStartClicked()
                        )
                        .pos(centerX - 40, centerY - 10)
                        .size(80, 20)
                        .build()
        );
    }

    private void onStartClicked() {
        com.arkcraft.network.ModNetwork.CHANNEL.sendToServer(
                new com.arkcraft.network.StartBattleC2SPacket()
        );
        this.onClose();
    }


    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(
                this.font,
                TITLE,
                this.width / 2,
                this.height / 2 - 40,
                0xFFFFFF
        );
    }
}
