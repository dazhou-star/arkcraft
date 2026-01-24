package com.arkcraft.registry;

import com.arkcraft.Arkcraft;
import com.arkcraft.block.ModBlocks;
import com.arkcraft.blockentity.LootBoxBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Arkcraft.MODID);

    public static final RegistryObject<BlockEntityType<LootBoxBlockEntity>> LOOT_BOX =
            BLOCK_ENTITIES.register(
                    "loot_box",
                    () -> BlockEntityType.Builder
                            .of(LootBoxBlockEntity::new, ModBlocks.LOOT_BOX.get())
                            .build(null)
            );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
