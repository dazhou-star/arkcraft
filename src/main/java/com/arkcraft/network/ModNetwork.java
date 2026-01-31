package com.arkcraft.network;

import com.arkcraft.Arkcraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(Arkcraft.MODID, "main"),
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals
            );

    private static int index = 0;

    public static void register() {

        CHANNEL.messageBuilder(
                        StartBattleC2SPacket.class,
                        index++
                )
                .encoder(StartBattleC2SPacket::encode)
                .decoder(StartBattleC2SPacket::decode)
                .consumerMainThread(StartBattleC2SPacket::handle)
                .add();

        CHANNEL.messageBuilder(
                        TDMapSyncS2CPacket.class,
                        index++
                )
                .encoder(TDMapSyncS2CPacket::encode)
                .decoder(TDMapSyncS2CPacket::decode)
                .consumerMainThread(TDMapSyncS2CPacket::handle)
                .add();

        CHANNEL.messageBuilder(
                QuitBattleC2SPacket.class,
                index++
        )
                .encoder(QuitBattleC2SPacket::encode)
                .decoder(QuitBattleC2SPacket::decode)
                .consumerMainThread(QuitBattleC2SPacket::handle)
                .add();
    }

}
