package com.arkcraft;

import com.arkcraft.client.FloatingTextManager;
import com.arkcraft.entity.ModEntities;
import com.arkcraft.item.ArkcraftCreativeTab;
import com.arkcraft.item.ModItems;
import com.arkcraft.network.ModNetwork;
import com.arkcraft.status.ModEffects;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Arkcraft.MODID)
public class Arkcraft {

    public static final String MODID = "arkcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Arkcraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // 注册物品
        ModItems.register(modEventBus);
        // 注册状态
        ModEffects.EFFECTS.register(modEventBus);
        // 注册实体
        ModEntities.ENTITIES.register(modEventBus);
        // 注册物品栏
        ArkcraftCreativeTab.register(modEventBus);
        // 注册网络通信
        ModNetwork.register();
    }

    @Mod.EventBusSubscriber(modid = Arkcraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void clientSetup(FMLClientSetupEvent event) {
            MinecraftForge.EVENT_BUS.register(FloatingTextManager.class);
        }
    }
}