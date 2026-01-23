package com.arkcraft.client;

import com.arkcraft.Arkcraft;
import com.arkcraft.map.TDMap;
import com.arkcraft.map.TDTile;
import com.arkcraft.map.TileType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TDDeployPreviewRenderer {

    // 测试用固定位置（与日志中的战斗起点一致）
    private static final BlockPos TEST_POS = new BlockPos(412, 127, -512);

    @SubscribeEvent
    public static void onWorldRender(RenderLevelStageEvent event) {
        // 仅在AFTER_BLOCK_ENTITIES阶段渲染（全版本兼容）
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        if (!ClientBattleState.isInBattle()) return;

        TDMap map = ClientBattleState.getCurrentMap();
        if (map == null) return;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        // ========== 核心：全版本兼容的渲染状态配置 ==========
        // 绑定正确的Shader（1.18+必需）
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        // 全局渲染状态设置（替代私有CompositeState）
        RenderSystem.enableDepthTest();    // 启用深度测试
        RenderSystem.disableCull();        // 禁用背面剔除
        RenderSystem.enableBlend();        // 启用混合
        RenderSystem.defaultBlendFunc();   // 默认混合模式
        RenderSystem.lineWidth(3.0F);      // 加宽线条

        // 1. 渲染测试盒子（验证渲染逻辑）
        renderTestBox(poseStack, bufferSource);

        // 2. 渲染所有有效Tile
        for (TDTile tile : map.allTiles()) {
            if (tile.type == TileType.INVALID) continue;
            renderTile(tile, poseStack, bufferSource);
        }

        // 结束批次渲染（使用内置的RenderType.LINES）
        bufferSource.endBatch(RenderType.LINES);

        // 恢复渲染状态（避免影响其他渲染）
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * 渲染测试盒子（固定位置，黄色醒目）
     */
    private static void renderTestBox(PoseStack poseStack, MultiBufferSource bufferSource) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.LINES);
        // 放大测试盒子，确保能看到
        AABB testBox = new AABB(
                TEST_POS.getX(), TEST_POS.getY() + 0.5, TEST_POS.getZ(),
                TEST_POS.getX() + 3, TEST_POS.getY() + 1.5, TEST_POS.getZ() + 3
        );

        // 修正：占位符数量匹配（解决实参数量错误）
        Arkcraft.LOGGER.info("[测试] 已渲染测试盒子在位置: X={}, Y={}, Z={}",
                TEST_POS.getX(), TEST_POS.getY(), TEST_POS.getZ());

        // 使用Minecraft内置方法渲染盒子（全版本兼容）
        LevelRenderer.renderLineBox(
                poseStack,
                consumer,
                testBox,
                1.0F, 1.0F, 0.0F, 1.0F // 黄色
        );
    }

    /**
     * 渲染单个Tile
     */
    private static void renderTile(TDTile tile, PoseStack poseStack, MultiBufferSource bufferSource) {
        // 确定Tile颜色：绿色（可部署）/红色（不可部署）
        float r = tile.deployable && !tile.occupied ? 0.0F : 1.0F;
        float g = tile.deployable && !tile.occupied ? 1.0F : 0.0F;
        float b = 0.0F;
        float a = 0.9F;

        BlockPos center = tile.center;
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.LINES);

        // 放大Tile盒子，提高可见性
        AABB tileBox = new AABB(
                center.getX() - 0.4, center.getY() + 0.2, center.getZ() - 0.4,
                center.getX() + 0.4, center.getY() + 0.3, center.getZ() + 0.4
        );

        // 使用内置方法渲染Tile盒子（避免手动绘制重复代码）
        LevelRenderer.renderLineBox(poseStack, consumer, tileBox, r, g, b, a);
    }
}