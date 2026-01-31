package com.arkcraft.network;

import com.arkcraft.td.BattleManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class QuitBattleC2SPacket {

    public QuitBattleC2SPacket() {}

    public static QuitBattleC2SPacket decode(ByteBuf buf) {
        return new QuitBattleC2SPacket();
    }
    public static void encode(
            QuitBattleC2SPacket msg,
            FriendlyByteBuf buf) {
        // 空白的
    }
    public static void handle(QuitBattleC2SPacket msg,
                              Supplier<NetworkEvent.Context> ctxSupplier
    ) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {

            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            if (!BattleManager.isInBattle(player)) {
                return;
            }

            BattleManager.quitBattle(player);
        });

        ctx.setPacketHandled(true);
    }
}
