package com.arkcraft.menu;

import com.arkcraft.blockentity.LootBoxBlockEntity;
import com.arkcraft.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LootBoxMenu extends AbstractContainerMenu {

    private final Container container;

    // 客户端构造器
    public LootBoxMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (LootBoxBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()));
    }

    // 服务端构造器
    public LootBoxMenu(int id, Inventory inv, LootBoxBlockEntity be) {
        super(ModMenus.LOOT_BOX.get(), id);
        this.container = be;

        // LootBox 1×9
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(container, col, 8 + col * 18, 18));
        }

        // 玩家背包 3×9
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 50 + row * 18));
            }
        }

        // 快捷栏
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 108));
        }
    }

    @Override
    public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
