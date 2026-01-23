package com.arkcraft.client.renderer;

import com.arkcraft.Arkcraft;
import com.arkcraft.entity.SPChargeProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.arkcraft.item.ModItems;

public class SPChargeProjectileRenderer extends EntityRenderer<SPChargeProjectile> {

    // 指向你自己的 Item 贴图，这里用注册的物品即可
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Arkcraft.MODID, "textures/item/sp_charge.png");

    public SPChargeProjectileRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15f;
    }

    @Override
    public void render(
            SPChargeProjectile entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        poseStack.pushPose();

        // 1️⃣ 获取玩家/相机 yaw
        float cameraYaw = Minecraft.getInstance().getEntityRenderDispatcher()
                .camera.getYRot(); // 摄像机 yaw

        // 2️⃣ 绕 Y 轴旋转，使物品水平面朝向相机
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-cameraYaw));

        // 3️⃣ 渲染你的 ItemStack
        ItemStack stack = new ItemStack(ModItems.SP_CHARGE_ITEM.get());
        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack,
                ItemDisplayContext.GROUND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                packedLight
        );

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }


    @Override
    public ResourceLocation getTextureLocation(SPChargeProjectile entity) {
        return TEXTURE; // 实体纹理引用，非空即可
    }
}
