package com.arkcraft.td.target;

import com.arkcraft.td.BattleContext;
import com.arkcraft.td.enemy.TDEnemy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 战利品箱目标（大世界战斗）
 */
public class LootCrateTarget implements TDTarget {

    private final BattleContext context;
    private final BlockPos pos;

    /** 最大完好度 */
    private final int maxDurability;

    /** 当前完好度 */
    private int durability;

    /** 实际存放的战利品 */
    private final List<ItemStack> loot = new ArrayList<>();

    private boolean destroyed = false;

    public LootCrateTarget(
            BattleContext context,
            BlockPos pos,
            int maxDurability,
            List<ItemStack> initialLoot
    ) {
        this.context = context;
        this.pos = pos;
        this.maxDurability = maxDurability;
        this.durability = maxDurability;
        this.loot.addAll(initialLoot);
    }

    @Override
    public BlockPos getPos() {
        return pos;
    }

    @Override
    public boolean isValid() {
        return !destroyed;
    }

    /**
     * 世界模式：敌人攻击箱子
     */
    @Override
    public void onAttacked(TDEnemy enemy) {
        if (destroyed) return;

        // 每次攻击扣 1 点完好度（后面你可以做成 enemy 的属性）
        durability--;

        // 同步按比例减少战利品
        reduceLoot();

        if (durability <= 0) {
            destroy();
        }
    }

    /**
     * 肉鸽模式下不会真的存在“箱子”，这里留空或直接 destroy
     */
    @Override
    public void onReached(TDEnemy enemy) {
        destroy();
    }

    /* ---------------- 内部逻辑 ---------------- */

    private void reduceLoot() {
        if (loot.isEmpty()) return;

        // 简单版本：每次攻击随机损失 1 个物品
        int index = context.random().nextInt(loot.size());
        loot.remove(index);
    }

    private void destroy() {
        if (destroyed) return;

        destroyed = true;

        // TODO：
        // 1. 触发事件（音效 / 粒子 / 日志）
        // 2. 通知 BattleContext：目标被破坏
        // 3. 通知客户端刷新显示
    }

    /* ---------------- 对外接口 ---------------- */

    public List<ItemStack> getRemainingLoot() {
        return loot;
    }

    public float getIntegrityRatio() {
        return durability / (float) maxDurability;
    }
}
