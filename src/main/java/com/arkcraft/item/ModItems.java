package com.arkcraft.item;

import com.arkcraft.Arkcraft;
import com.arkcraft.block.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Arkcraft.MODID);

    // 注册武器
    public static final RegistryObject<BlkkgtItem> blkkgt =
            ITEMS.register("blkkgt", () -> new BlkkgtItem(new Item.Properties()));
    public static final RegistryObject<SlchanItem> slchan =
            ITEMS.register("slchan", () -> new SlchanItem(new Item.Properties()));
    public static final RegistryObject<WeedyItem> weedy =
            ITEMS.register("weedy", () -> new WeedyItem(new Item.Properties()));
    public static final RegistryObject<KroosItem> kroos =
            ITEMS.register("kroos", () -> new KroosItem(new Item.Properties()));

    // 注册道具
    public static final RegistryObject<Item> PRTS =
            ITEMS.register("prts", () -> new PRTSItem(new Item.Properties()));
    public static final RegistryObject<Item> originite_prime =
            ITEMS.register("originite_prime", () -> new OriginitePrimeItem(new Item.Properties()));
    public static final RegistryObject<Item> HeadHuntingPermit =
            ITEMS.register("headhunting_permit", () -> new HeadHuntingPermitItem(new Item.Properties()));
    public static final RegistryObject<Item> TenRollHeadHuntingPermit =
            ITEMS.register("tenroll_headhunting_permit", () -> new TenRollHeadHuntingPermitItem(new Item.Properties()));
    public static final RegistryObject<Item> SP_CHARGE_ITEM =
            ITEMS.register("sp_charge_item",
                    () -> new SPChargeItem(new Item.Properties().stacksTo(16)));

    // 注册方块
    public static final RegistryObject<Item> Loot_Box_Item =
            ITEMS.register("loot_box", () -> new BlockItem(ModBlocks.LOOT_BOX.get(), new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
