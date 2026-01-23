package com.arkcraft.client;

import com.arkcraft.Arkcraft;
import com.arkcraft.status.ModEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = Arkcraft.MODID,
        value = Dist.CLIENT
)
public class ShiveringHeadIconRenderer {

    private static final ResourceLocation ICON =
            new ResourceLocation(Arkcraft.MODID, "textures/status/shivering.png");

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();

        // 只渲染有战栗效果的实体
        if (!entity.hasEffect(ModEffects.SHIVERING.get())) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        EntityRenderDispatcher dispatcher =
                Minecraft.getInstance().getEntityRenderDispatcher();

        poseStack.pushPose();

        // 移动到头顶
        poseStack.translate(0.0D, entity.getBbHeight() + 0.5D, 0.0D);

        // 始终朝向摄像机
        poseStack.mulPose(dispatcher.cameraOrientation());

        float scale = 0.025F;
        poseStack.scale(-scale, -scale, scale);

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, ICON);
        RenderSystem.enableBlend();

        GuiGraphics gg = new GuiGraphics(
                Minecraft.getInstance(),
                Minecraft.getInstance().renderBuffers().bufferSource()
        );

        // 画 16x16 图标
        gg.blit(
                ICON,
                -8, -8,
                0, 0,
                16, 16,
                16, 16
        );

        RenderSystem.disableBlend();
        poseStack.popPose();
    }
}
