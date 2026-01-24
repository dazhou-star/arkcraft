package com.arkcraft.td.target;

import com.arkcraft.td.enemy.TDEnemy;
import net.minecraft.core.BlockPos;

/**
 * 塔防目标抽象
 * 敌人只与 TDTarget 交互，不关心具体实现
 */
public interface TDTarget {

    /** 目标在世界中的位置（寻路终点） */
    BlockPos getPos();

    /** 目标是否仍然有效（未被破坏 / 未失效） */
    boolean isValid();

    /** 世界模式：敌人攻击目标 */
    void onAttacked(TDEnemy enemy);

    /** 肉鸽 / 特殊模式：敌人“触达”目标 */
    void onReached(TDEnemy enemy);
}
