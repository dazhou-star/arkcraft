package com.arkcraft.item;

import com.arkcraft.entity.ModEntities;
import com.arkcraft.entity.SPChargeProjectile;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import static com.arkcraft.item.ArkcraftItemCategory.CONSUMABLE;

public class SPChargeItem extends ArkcraftItem {

    public SPChargeItem(Properties properties) {
        super(properties, CONSUMABLE, ArkcraftItemRarity.BLUE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            SPChargeProjectile projectile = new SPChargeProjectile(level, player);
            projectile.setItem(stack); // 投掷物显示手里物品
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), -20.0F, 0.7F, 1.0F);
            level.addFreshEntity(projectile);
        }

        if (!player.isCreative()) {
            stack.shrink(1); // 扔一次消耗一个
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
