package com.arkcraft.entity;

import com.arkcraft.Arkcraft;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;

public class OperatorEntity extends PathfinderMob {

    // SynchedEntityData 同步字段
    private static final EntityDataAccessor<String> SKIN =
            SynchedEntityData.defineId(OperatorEntity.class, EntityDataSerializers.STRING);

    // 默认皮肤
    private static final ResourceLocation DEFAULT_SKIN =
            new ResourceLocation(Arkcraft.MODID, "textures/entity/operator/default.png");

    public OperatorEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /** 创建属性（EntityType注册时使用） */
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ARMOR, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        // 默认皮肤
        this.entityData.define(SKIN, DEFAULT_SKIN.toString());
    }

    /** 设置皮肤 */
    public void setSkin(ResourceLocation skinLocation) {
        if (skinLocation != null) {
            this.entityData.set(SKIN, skinLocation.toString());
        } else {
            this.entityData.set(SKIN, DEFAULT_SKIN.toString());
        }
    }

    /** 获取皮肤 */
    public ResourceLocation getSkin() {
        String path = this.entityData.get(SKIN);
        if (path == null || path.isEmpty()) return DEFAULT_SKIN;
        return new ResourceLocation(path);
    }

    @Override
    protected void registerGoals() {
        // 先空着
    }

    // ================== NBT 存档 ==================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("OperatorSkin", this.entityData.get(SKIN));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("OperatorSkin", 8)) { // 8 = String
            this.entityData.set(SKIN, tag.getString("OperatorSkin"));
        } else {
            this.entityData.set(SKIN, DEFAULT_SKIN.toString());
        }
    }
}
