package com.arkcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class FloatingTextManager {

    /* ================== 数据结构 ================== */
    public static class FloatingText {
        public String text;
        public Vec3 pos;
        public int baseColor;     // 0xRRGGBB
        public int age = 0;
        public int lifetime;
        public double riseSpeed;
        public float baseScale;
        public boolean fadeOut;
        public boolean scaleUp;

        public FloatingText(String text, Vec3 pos, int baseColor,
                            int lifetime, double riseSpeed,
                            float baseScale, boolean fadeOut, boolean scaleUp) {
            this.text = text;
            this.pos = pos;
            this.baseColor = baseColor;
            this.lifetime = lifetime;
            this.riseSpeed = riseSpeed;
            this.baseScale = baseScale;
            this.fadeOut = fadeOut;
            this.scaleUp = scaleUp;
        }

        public void tick() {
            pos = pos.add(0, riseSpeed, 0);
            age++;
        }

        public boolean dead() {
            return age >= lifetime;
        }

        public float alpha() {
            return fadeOut ? 1f - (float) age / lifetime : 1f;
        }

        public float scale() {
            return scaleUp
                    ? baseScale * (1f + (float) age / lifetime)
                    : baseScale;
        }
    }

    /* ================== 容器 ================== */
    private static final List<FloatingText> TEXTS = new LinkedList<>();

    /* ================== API ================== */
    public static void spawn(String text, Vec3 pos, int color, int lifetime,
                             double riseSpeed, float scale, boolean fadeOut, boolean scaleUp) {
        if (text == null || text.isEmpty()) return;
        synchronized (TEXTS) { // ✅ 保证线程安全
            TEXTS.add(new FloatingText(text, pos, color, lifetime, riseSpeed, scale, fadeOut, scaleUp));
        }
    }

    public static void spawnSP(int sp, LivingEntity entity) {
        Vec3 pos = entity.getEyePosition().add(0, 0.5, 0);
        spawn("SP + " + sp, pos, 0x00FF00, 30, 0.05, 0.2f, true, false);
    }

    public static void spawnDamage(String text, LivingEntity entity) {
        Vec3 pos = entity.getEyePosition().add(0, 0.5, 0);
        spawn(text, pos, 0xFF5555, 40, 0.04, 0.3f, true, true);
    }

    /* ================== Tick ================== */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        synchronized (TEXTS) { // ✅ 保证 tick 删除安全
            Iterator<FloatingText> it = TEXTS.iterator();
            while (it.hasNext()) {
                FloatingText t = it.next();
                t.tick();
                if (t.dead()) it.remove();
            }
        }
    }

    /* ================== 渲染 ================== */
    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = mc.renderBuffers().bufferSource();
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();

        List<FloatingText> snapshot;
        synchronized (TEXTS) { // ✅ 渲染快照，防止并发修改
            snapshot = new ArrayList<>(TEXTS);
        }

        for (FloatingText t : snapshot) {
            if (t.text == null || t.text.isEmpty()) continue;

            poseStack.pushPose();

            // 世界坐标 → 相机坐标
            poseStack.translate(t.pos.x - cam.x, t.pos.y - cam.y, t.pos.z - cam.z);

            // ================== Billboard 核心 ==================
            // 旋转平面，让它正对玩家
            // mc.gameRenderer.getMainCamera().rotation() 返回摄像机旋转 quaternion
            poseStack.mulPose(mc.gameRenderer.getMainCamera().rotation());

            // 缩放，模仿名字标签效果
            double distanceSqr = mc.player.distanceToSqr(t.pos.x, t.pos.y, t.pos.z);
            float dist = (float) Math.sqrt(distanceSqr);

            float raw = dist * 0.025f;

// 平滑贴脸
            float smooth = Mth.lerp(
                    Mth.clamp(dist / 5f, 0f, 1f),
                    0.8f,
                    raw
            );

            float scale = t.scale() * smooth;

            poseStack.scale(-scale, -scale, scale);

            // ================== 颜色 + alpha ==================
            int alpha = (int)(t.alpha() * 255);
            int color = (alpha << 24) | (t.baseColor & 0xFFFFFF);

            // FormattedCharSequence
            FormattedCharSequence seq = Component.literal(t.text).getVisualOrderText();

            // ================== 渲染 ==================
            RenderSystem.disableDepthTest(); // 保证浮动文字在前面显示
            font.drawInBatch(
                    seq,
                    -font.width(t.text) / 2f, // 居中
                    0,
                    color,
                    false,
                    poseStack.last().pose(),
                    buffer,
                    Font.DisplayMode.NORMAL,
                    0,
                    15728880
            );
            RenderSystem.enableDepthTest();

            poseStack.popPose();
        }
    }


    /* ================== 初始化注册 ================== */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(FloatingTextManager.class);
    }
}
