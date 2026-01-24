package com.arkcraft.entity;

import com.arkcraft.Arkcraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {

    // ★ 就是这里：ENTITIES
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Arkcraft.MODID);

    public static final RegistryObject<EntityType<SPChargeProjectile>> SP_CHARGE_PROJECTILE =
            ENTITIES.register("sp_charge_projectile",
                    () -> EntityType.Builder
                            .<SPChargeProjectile>of(SPChargeProjectile::new, MobCategory.MISC)
                            .sized(0.25f, 0.25f)
                            .clientTrackingRange(64)
                            .updateInterval(10)
                            .build("sp_charge_projectile")
            );
    public static final RegistryObject<EntityType<OperatorEntity>> OPERATOR =
            ENTITIES.register("operator", () ->
                    EntityType.Builder
                            .of(OperatorEntity::new, MobCategory.MISC)
                            .sized(0.6F, 1.8F)
                            .clientTrackingRange(8)
                            .build("operator")
            );
}
