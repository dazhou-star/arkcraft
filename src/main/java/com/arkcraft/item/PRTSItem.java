package com.arkcraft.item;

import com.arkcraft.Arkcraft;
import com.arkcraft.client.gui.PRTSScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PRTSItem extends ArkcraftItem {

    public PRTSItem(Properties properties) {
        super(properties, ArkcraftItemCategory.OTHER, ArkcraftItemRarity.RAINBOW);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            PRTSScreen.open();
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
