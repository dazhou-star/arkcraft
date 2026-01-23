package com.arkcraft.sp;

import net.minecraft.world.item.ItemStack;

public interface ISPWeapon {

    float getSpCurrent(ItemStack stack);

    int getMaxSP(ItemStack stack);

    void setSP(ItemStack stack, float value);

    default void addSP(ItemStack stack, float amount) {
        float sp = getSpCurrent(stack);
        int max = getMaxSP(stack);
        setSP(stack, Math.min(max, sp + amount));
    }
}
