package com.arkcraft.network;

import com.arkcraft.td.BattleManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StartBattleC2SPacket {

    public StartBattleC2SPacket() {}

    public static void encode(
            StartBattleC2SPacket msg,
            FriendlyByteBuf buf
    ) {
        // 目前无需数据
    }

    public static StartBattleC2SPacket decode(FriendlyByteBuf buf) {
        return new StartBattleC2SPacket();
    }

    public static void handle(
            StartBattleC2SPacket msg,
            Supplier<NetworkEvent.Context> ctxSupplier
    ) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {

            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            if (BattleManager.isInBattle(player)) {
                return;
            }

            BattleManager.startBattle(player);
        });

        ctx.setPacketHandled(true);
    }
}
