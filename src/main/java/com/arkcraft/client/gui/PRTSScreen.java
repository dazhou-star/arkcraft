package com.arkcraft.client.gui;

import com.arkcraft.network.ModNetwork;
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
        int buttonH = 20;
        int alignH = 10;

        this.addRenderableWidget(
                Button.builder(
                                Component.literal("准备行动"),
                                button -> onPrepareBattleClicked()
                        )
                        .pos(centerX - 40, centerY + alignH)
                        .size(80,20)
                        .build()
        );
        // “开始行动”按钮
        this.addRenderableWidget(
                Button.builder(
                                Component.literal("开始行动"),
                                button -> onStartClicked()
                        )
                        .pos(centerX - 40, centerY + alignH + buttonH)
                        .size(80, 20)
                        .build()
        );
        this.addRenderableWidget(
                Button.builder(
                                Component.literal("退出行动"),
                                button -> onQuitClicked()
                        )
                        .pos(centerX - 40, centerY + alignH + 2 * buttonH)
                        .size(80,20)
                        .build()
        );
    }

    private void onPrepareBattleClicked() {

    }

    private void onQuitClicked() {
        ModNetwork.CHANNEL.sendToServer(
                new com.arkcraft.network.QuitBattleC2SPacket()
        );
        this.onClose();
    }

    private void onStartClicked() {
        ModNetwork.CHANNEL.sendToServer(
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
