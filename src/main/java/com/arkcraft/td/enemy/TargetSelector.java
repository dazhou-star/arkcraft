package com.arkcraft.td.enemy;

import com.arkcraft.td.BattleContext;
import com.arkcraft.td.target.TDTarget;
import net.minecraft.core.BlockPos;

public class TargetSelector {

    public static TDTarget pick(BattleContext ctx, BlockPos from) {
        // 临时：随便拿一个目标
        return ctx.getTargets().stream().findFirst().orElse(null);
    }
}
