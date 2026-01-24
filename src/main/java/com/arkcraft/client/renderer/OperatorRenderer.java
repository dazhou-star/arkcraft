package com.arkcraft.client.renderer;

import com.arkcraft.Arkcraft;
import com.arkcraft.entity.OperatorEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

/**
 * 干员实体渲染器
 * 使用本地贴图（ResourceLocation）
 */
public class OperatorRenderer
        extends MobRenderer<OperatorEntity, PlayerModel<OperatorEntity>> {

    public OperatorRenderer(EntityRendererProvider.Context ctx) {
        super(
                ctx,
                new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), // false = Steve
                0.5F
        );

        // 支持手持物品
        this.addLayer(new ItemInHandLayer<>(this, ctx.getItemInHandRenderer()));

    }

    @Override
    public ResourceLocation getTextureLocation(OperatorEntity entity) {
        ResourceLocation skin = entity.getSkin();
        return skin != null ? skin : DefaultPlayerSkin.getDefaultSkin();
    }
}