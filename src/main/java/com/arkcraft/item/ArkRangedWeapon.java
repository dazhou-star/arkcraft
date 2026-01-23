package com.arkcraft.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class ArkRangedWeapon extends ArkWeapon {

    protected float attack;       // 投掷物基础伤害
    protected float attackSpeed;  // 攻速，会转为 cooldown

    protected int cooldown;       // 计算后的冷却，tick

    protected ArkRangedWeapon(String name, float attack, float attackSpeed, Item.Properties properties, ArkcraftItemRarity rarity) {
        super(name, attack, attackSpeed, properties, rarity);
        this.attack = attack;
        this.attackSpeed = attackSpeed;

        // 转换攻速为 cooldown
        this.cooldown = attackSpeedToCooldown(attackSpeed);
    }

    private int attackSpeedToCooldown(float attackSpeed) {
        // Minecraft 近战公式类似: 攻速越快，CD 越短
        // 这里简单示例：
        return Math.max(1, (int) (20f / attackSpeed)); // 20 tick / 秒
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ensureSP(stack);

        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                tryStartSkill(player, stack); // Shift+右键触发技能
            } else {
                fire(level, player, stack); // 普通射击
                player.getCooldowns().addCooldown(this, cooldown);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }


    /**
     * 远程武器发射逻辑
     * 每个子类需要实现，使用 this.attack 作为基础伤害
     */
    protected abstract void fire(Level level, Player player, ItemStack stack);
}

