package com.arkcraft.item;

import com.arkcraft.skill.KroosSkill;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Random;

public class KroosItem extends ArkRangedWeapon {

    private final Random random = new Random();

    public KroosItem(Item.Properties properties) {
        super("克洛丝", 2f, 3.0f, properties, ArkcraftItemRarity.BLUE); // attack=2，attackSpeed=3（每秒3发）

        addTalent("攻击时，20%几率当次攻击的攻击力提升至150%");

        setSkill(new KroosSkill(),
                "攻击回复",
                "自动触发",
                "下次攻击时连续射击2次，每次造成攻击力140%的远程物理伤害");

        this.spMax = 4;
        this.spRegen = 0;
    }

    @Override
    protected void fire(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) return;

        float finalAttack = attack; // 基础攻击力
        if (random.nextFloat() < 0.2f) finalAttack *= 1.5f; // 20% 暴击

        int shots = 1;

        // 回复 SP 并判断连射
        if (getSpCurrent(stack) >= spMax) {
            setSP(stack, 0);
            shots = 2;
        }
        addSP(stack, 1);

        // 发射箭矢
        for (int i = 0; i < shots; i++) {
            Arrow arrow = new Arrow(level, player);
            arrow.setBaseDamage(finalAttack * 1.4f); // 技能倍率
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, 3f, 1f);
            level.addFreshEntity(arrow);
        }

        // 攻击冷却（使用 attackSpeed → cooldown 已在父类计算）
        player.getCooldowns().addCooldown(this, cooldown);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // shift 右键触发技能
        if (player.isShiftKeyDown()) {
            tryStartSkill(player, stack);
        } else {
            if (!level.isClientSide) fire(level, player, stack);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // 远程武器不需要 hurtEnemy，保留近战逻辑可删掉
}