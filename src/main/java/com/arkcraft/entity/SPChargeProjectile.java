package com.arkcraft.entity;

import com.arkcraft.Arkcraft;
import com.arkcraft.sp.ISPWeapon;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

import java.util.List;

import static com.arkcraft.client.FloatingTextManager.spawnSP;

public class SPChargeProjectile extends ThrowableItemProjectile {

    private static final int RADIUS = 5;
    private static final int SP_AMOUNT = 5;

    public SPChargeProjectile(EntityType<? extends SPChargeProjectile> type, Level level) {
        super(type, level);
    }

    public SPChargeProjectile(Level level, LivingEntity owner) {
        super(ModEntities.SP_CHARGE_PROJECTILE.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.EXPERIENCE_BOTTLE; // 附魔之瓶贴图
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);

        // SP 增加逻辑只在服务器端执行
        if (!level().isClientSide) {

            ServerLevel server = (ServerLevel) level();
            spawnBreakParticles(server);

            AABB box = new AABB(
                    getX() - RADIUS, getY() - RADIUS, getZ() - RADIUS,
                    getX() + RADIUS, getY() + RADIUS, getZ() + RADIUS
            );

            List<LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, box);
            for (LivingEntity entity : entities) {
                ItemStack stack = entity.getMainHandItem();
                if (stack.getItem() instanceof ISPWeapon spWeapon) {
                    spWeapon.addSP(stack, SP_AMOUNT);
                    spawnSP(SP_AMOUNT, entity);
                }
            }
        }

        discard(); // 投掷物销毁
    }

    private void spawnBreakParticles(ServerLevel server) {
        int color = 0x82b92e; // 草绿色
        double r = ((color >> 16) & 0xFF) / 255.0;
        double g = ((color >> 8) & 0xFF) / 255.0;
        double b = (color & 0xFF) / 255.0;

        server.sendParticles(
                new DustParticleOptions(new Vector3f((float)r, (float)g, (float)b), 1.5f),
                getX(), getY(), getZ(),
                100,
                RADIUS, 0.5, RADIUS,
                0.1
        );

    }


}
