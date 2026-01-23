package com.arkcraft.status;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class ShiveringEffect extends MobEffect {

    public ShiveringEffect() {
        super(MobEffectCategory.HARMFUL, 0x99CCFF);
    }

    /**
     * 施加战栗效果
     */
    public static void apply(LivingEntity target, int duration) {
        if (target == null) return;

        target.addEffect(
                new MobEffectInstance(ModEffects.SHIVERING.get(), duration)
        );
    }

    /**
     * 判断是否战栗（唯一正确来源）
     */
    public static boolean has(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModEffects.SHIVERING.get());
    }
}
