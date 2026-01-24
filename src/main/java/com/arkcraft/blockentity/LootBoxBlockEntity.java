package com.arkcraft.blockentity;

import com.arkcraft.menu.LootBoxMenu;
import com.arkcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LootBoxBlockEntity extends BlockEntity implements Container, MenuProvider {

    private static final int SIZE = 9;
    private final ItemStack[] items = new ItemStack[SIZE];

    public LootBoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOOT_BOX.get(), pos, state);
        for (int i = 0; i < SIZE; i++) items[i] = ItemStack.EMPTY;
    }

    /* ================= Container ================= */
    @Override
    public int getContainerSize() { return SIZE; }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) { return items[slot]; }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = items[slot].split(amount);
        setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = items[slot];
        items[slot] = ItemStack.EMPTY;
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) { items[slot] = stack; setChanged(); }

    @Override
    public boolean stillValid(Player player) {
        return level != null &&
                level.getBlockEntity(worldPosition) == this &&
                player.distanceToSqr(worldPosition.getX() + 0.5,
                        worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5) <= 64;
    }

    @Override
    public void clearContent() { for (int i = 0; i < SIZE; i++) items[i] = ItemStack.EMPTY; }

    /* ================= MenuProvider ================= */
    @Override
    public Component getDisplayName() { return Component.literal("战利品箱"); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        return new LootBoxMenu(id, playerInv, this);
    }

    /* ================= 掉落 ================= */
    public void dropContents(Level level, BlockPos pos) {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }
}
