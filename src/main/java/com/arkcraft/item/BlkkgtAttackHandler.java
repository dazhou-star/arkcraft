package com.arkcraft.item;

import com.arkcraft.status.ShiveringEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = "arkcraft", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BlkkgtAttackHandler {

    private static final Random random = new Random();

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();

        // 只处理手持 BlkkgtItem 时
        if (!(player.getMainHandItem().getItem() instanceof BlkkgtItem)) return;

        if (!(event.getTarget() instanceof LivingEntity target)) return;

        BlkkgtItem item = (BlkkgtItem) player.getMainHandItem().getItem();
        float baseAttack = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);

        // 1️⃣ 普通攻击双击
        for (int i = 0; i < 2; i++) {
            target.hurt(player.damageSources().playerAttack(player), baseAttack);
        }

        // 2️⃣ 10%几率触发攻击力提升 + 战栗
        if (random.nextFloat() < 0.1f) {
            target.hurt(player.damageSources().playerAttack(player), baseAttack * 1.7f);
            ShiveringEffect.apply(target, 100); // 5秒 = 100 ticks
        }

        // 3️⃣ 攻击战栗目标无视25%防御
        if (ShiveringEffect.has(target)) {
            target.hurt(player.damageSources().playerAttack(player), baseAttack * 0.75f);
        }

        // 取消原版伤害，完全由我们控制
        event.setCanceled(true);
    }
}
