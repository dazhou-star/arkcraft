package com.arkcraft.registry;

import com.arkcraft.Arkcraft;
import com.arkcraft.menu.LootBoxMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Arkcraft.MODID);

    public static final RegistryObject<MenuType<LootBoxMenu>> LOOT_BOX =
            MENUS.register("loot_box", () -> IForgeMenuType.create(LootBoxMenu::new));

    public static void register(IEventBus bus) { MENUS.register(bus); }
}
