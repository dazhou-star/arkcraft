package com.arkcraft.item;

import com.arkcraft.Arkcraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ArkcraftCreativeTab {

    // Tab 注册表
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Arkcraft.MODID);

    // Arkcraft 创造模式 Tab
    public static final RegistryObject<CreativeModeTab> ARKCRAFT_TAB = CREATIVE_MODE_TABS.register("arkcraft",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.blkkgt.get()))   // Tab 图标
                    .title(Component.literal("Arkcraft"))             // Tab 标题
                    .displayItems((parameters, output) -> {
                        // 把 ModItems 里的物品都添加到 Tab
                        output.accept(ModItems.blkkgt.get());
                        output.accept(ModItems.slchan.get());
                        output.accept(ModItems.weedy.get());
                        output.accept(ModItems.kroos.get());
                        output.accept(ModItems.PRTS.get());
                        output.accept(ModItems.originite_prime.get());
                        output.accept(ModItems.HeadHuntingPermit.get());
                        output.accept(ModItems.TenRollHeadHuntingPermit.get());
                        output.accept(ModItems.SP_CHARGE_ITEM.get());
                    })
                    .build()
    );

    // 对外注册方法，主类调用
    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
