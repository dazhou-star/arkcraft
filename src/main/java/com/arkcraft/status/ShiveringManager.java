package com.arkcraft.status;

import com.arkcraft.Arkcraft;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.LivingEntity;

@Mod.EventBusSubscriber(
        modid = Arkcraft.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class ShiveringManager {

    /**
     * 【最早阶段】阻止攻击 —— 没有任何受伤表现
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {

        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        if (ShiveringEffect.has(attacker)) {
            event.setCanceled(true);
        }
    }

    /**
     * 【保险】防止其他模组 / 非常规路径造成伤害
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {

        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        if (ShiveringEffect.has(attacker)) {
            event.setCanceled(true);
        }
    }
}
