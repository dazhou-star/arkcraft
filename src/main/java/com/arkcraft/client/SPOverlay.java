package com.arkcraft.client;

import com.arkcraft.item.ArkWeapon;
import com.arkcraft.skill.PlayerSkillManager;
import com.arkcraft.skill.SkillInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "arkcraft", value = Dist.CLIENT)
public class SPOverlay {

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        GuiGraphics gui = event.getGuiGraphics();

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof ArkWeapon weapon)) return;

        float spMax = weapon.getMaxSP(stack);
        if (spMax <= 0) return;

        float spCurrent = weapon.getSpCurrent(stack);

        // 判断技能是否正在持续
        SkillInstance activeSkill = PlayerSkillManager.getActiveSkill(player);
        boolean isSkillActive = activeSkill != null && !activeSkill.isFinished();

        // 如果技能正在持续，SP随剩余时间归零
        if (isSkillActive) {
            int remainingTicks = activeSkill.getRemainingTicks();
            int totalTicks = activeSkill.getDurationTicks();
            spCurrent = (float) totalTicks > 0 ? spMax * remainingTicks / totalTicks : 0;
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int barWidth = 182;
        int barHeight = 5;
        int x = (screenWidth - barWidth) / 2;
        int y = screenHeight - 40; // 避免遮挡状态条

        // 背景条（深灰）
        gui.fill(x, y, x + barWidth, y + barHeight, 0xFF222222);

        // SP 填充条颜色
        int color;
        if (isSkillActive) {
            color = 0xFFFFA500; // 橙色
        } else if (spCurrent >= spMax) {
            color = 0xFFFFFF00; // 黄色
        } else {
            color = 0xFF00FF00; // 绿色
        }

        // 填充长度
        int fill = (int) ((spCurrent / spMax) * barWidth);
        gui.fill(x, y, x + fill, y + barHeight, color);

        // 数字显示
        String text = Math.round(spCurrent) + " / " + Math.round(spMax);
        gui.drawString(mc.font, text, x + (barWidth - mc.font.width(text)) / 2, y - 10, 0xFFFFFFFF, false);
    }
}
