package com.arkcraft.event;

import com.arkcraft.entity.ModEntities;
import com.arkcraft.entity.OperatorEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "arkcraft", bus = Mod.EventBusSubscriber.Bus.MOD)
public class EntityAttributeEvents {

    @SubscribeEvent
    public static void onAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(
                ModEntities.OPERATOR.get(),
                OperatorEntity.createAttributes().build()
        );
    }
}
