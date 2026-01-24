package com.arkcraft.block;

import com.arkcraft.Arkcraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {

    /* ==================== Deferred Register ==================== */

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Arkcraft.MODID);

    /* ==================== Blocks ==================== */

    public static final RegistryObject<Block> LOOT_BOX = BLOCKS.register(
            "loot_box",
            () -> new LootBoxBlock(
                    Block.Properties.of()
                            .strength(2.0F)
                            .noOcclusion()
            )
    );

    /* ==================== Block Items ==================== */

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Arkcraft.MODID);

    public static final RegistryObject<Item> LOOT_BOX_ITEM = ITEMS.register(
            "loot_box",
            () -> new BlockItem(
                    LOOT_BOX.get(),
                    new Item.Properties()
            )
    );

    /* ==================== 注册方法 ==================== */

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }
}
