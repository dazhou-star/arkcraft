package com.arkcraft.td;

import com.arkcraft.map.TDMap;
import com.arkcraft.map.TDMapBuilder;
import com.arkcraft.debug.TDMapDebugPainter;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.network.TDMapSyncS2CPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BattleManager {

    /** 当前正在进行塔防战斗的玩家 */
    private static final Map<UUID, BattleContext> ACTIVE_BATTLES = new HashMap<>();

    public static void startBattle(ServerPlayer player) {
        BlockPos origin = player.blockPosition();

        BattleContext ctx = new BattleContext(
                player.getUUID(),
                origin
        );

        // ① 构建 TDMap（服务端权威）
        TDMap map = TDMapBuilder.build(
                player.serverLevel(),
                origin,
                10
        );

        ctx.setMap(map);
        ACTIVE_BATTLES.put(player.getUUID(), ctx);

        // ⭐ 调试：用羊毛刷出地块类型
        TDMapDebugPainter.paint(
                player.serverLevel(),
                map
        );

        // ③ 生成战利品箱（⭐ 新增）
        BattleLootSpawner.spawn(
                player.serverLevel(),
                ctx
        );

        player.sendSystemMessage(
                Component.literal(
                        "[Arkcraft] 塔防战斗已开始，起点: " + origin
                )
        );

        System.out.println(
                "[Arkcraft] Battle started by "
                        + player.getGameProfile().getName()
                        + " at " + origin
        );

        // ② 同步地图到客户端
        ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new TDMapSyncS2CPacket(map)
        );
    }

    /**
     * 主动退出战斗
     */
    public static void quitBattle(ServerPlayer player) {

        BattleContext ctx = ACTIVE_BATTLES.remove(player.getUUID());
        if (ctx == null) return;

        // ⭐ 删除战利品箱
        BattleLootSpawner.clear(
                player.serverLevel(),
                ctx
        );

        player.sendSystemMessage(
                Component.literal(
                        "[Arkcraft] 已退出塔防战斗"
                )
        );
    }


    public static boolean isInBattle(ServerPlayer player) {
        return ACTIVE_BATTLES.containsKey(player.getUUID());
    }

    public static BattleContext get(ServerPlayer player) {
        return ACTIVE_BATTLES.get(player.getUUID());
    }
}
