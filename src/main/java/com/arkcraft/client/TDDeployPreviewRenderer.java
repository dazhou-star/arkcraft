package com.arkcraft.client;

import com.arkcraft.map.TDMap;
import com.arkcraft.map.TDTile;
import com.arkcraft.map.TileType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TDDeployPreviewRenderer {

    @SubscribeEvent
    public static void onWorldRender(RenderLevelStageEvent event) {
        // 仅在 AFTER_BLOCK_ENTITIES 阶段渲染
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        if (!ClientBattleState.isInBattle()) return;

        TDMap map = ClientBattleState.getCurrentMap();
        if (map == null) return;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        // 遍历渲染所有有效 Tile
        for (TDTile tile : map.allTiles()) {
            if (tile.type == TileType.INVALID) continue;
            renderTile(tile, poseStack, bufferSource);
        }

        // 提交渲染批次
        bufferSource.endBatch(RenderType.lines());
    }

    /**
     * 渲染单个 Tile
     */
    private static void renderTile(TDTile tile, PoseStack poseStack, MultiBufferSource bufferSource) {
        BlockPos center = tile.center;

        // Tile 盒子范围
        AABB aabb = new AABB(
                center.getX() - 0.5, center.getY(), center.getZ() - 0.5,
                center.getX() + 0.5, center.getY() + 0.2, center.getZ() + 0.5
        );

        // 根据可部署性设置颜色：绿色可部署，红色不可部署
        float r = tile.deployable && !tile.occupied ? 0f : 1f;
        float g = tile.deployable && !tile.occupied ? 1f : 0f;
        float b = 0f;
        float a = 0.6f;

        // 使用内置方法渲染线框盒子
        LevelRenderer.renderLineBox(poseStack, bufferSource.getBuffer(RenderType.lines()), aabb, r, g, b, a);
    }
}
