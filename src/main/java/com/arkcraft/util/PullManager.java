package com.arkcraft.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber
public class PullManager {

    private static final Map<UUID, PullData> PULLING = new ConcurrentHashMap<>();

    /**
     * 开始拉扯
     *
     * @param player 拉扯来源
     * @param target 被拉实体
     * @param durationTicks 持续 tick（推荐 6~12）
     * @param strength 拉扯力度（推荐 0.10 ~ 0.18）
     */
    public static void startPull(Player player, LivingEntity target, int durationTicks, double strength) {
        if (player == null || target == null) return;
        if (target.level().isClientSide) return;

        PULLING.put(
                target.getUUID(),
                new PullData(player, target, durationTicks, strength)
        );
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Iterator<Map.Entry<UUID, PullData>> it = PULLING.entrySet().iterator();
        while (it.hasNext()) {
            PullData data = it.next().getValue();
            if (!data.tick()) {
                it.remove();
            }
        }
    }

    // ================= 内部数据 =================

    private static class PullData {
        private final Player player;
        private final LivingEntity target;
        private final double strength;
        private int ticksLeft;

        PullData(Player player, LivingEntity target, int ticks, double strength) {
            this.player = player;
            this.target = target;
            this.ticksLeft = ticks;
            this.strength = strength;
        }

        boolean tick() {
            if (ticksLeft-- <= 0) return false;
            if (!player.isAlive() || !target.isAlive()) return false;
            if (target.level().isClientSide) return false;

            Vec3 dir = player.position().subtract(target.position());
            double distance = dir.length();

            // 如果已经非常接近玩家，就停止
            if (distance < 1.2) return false;

            // 根据距离动态调整拉力，越近越小
            double adjustedStrength = Math.min(strength, distance / 5.0);

            // 计算拉力向量
            Vec3 pull = dir.normalize().scale(adjustedStrength);

            // 限制最大速度
            Vec3 newVelocity = target.getDeltaMovement().add(pull);
            double maxSpeed = 0.5; // 你可以根据需求调节
            if (newVelocity.length() > maxSpeed) {
                newVelocity = newVelocity.normalize().scale(maxSpeed);
            }

            target.setDeltaMovement(newVelocity);
            target.hurtMarked = true;

            return true;
        }

    }
}
