package com.arkcraft.td;

import com.arkcraft.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public class BattleLootSpawner {

    /**
     * 在战斗开始时生成战利品箱
     */
    public static void spawn(ServerLevel level, BattleContext ctx) {

        // 示例：在 origin 周围固定生成 3 个箱子
        BlockPos base = ctx.origin;

        BlockPos[] positions = new BlockPos[] {
                base.offset(4, 0, 4),
                base.offset(-4, 0, 4),
                base.offset(0, 0, -6)
        };

        for (BlockPos posXZ : positions) {

            BlockPos surface = findSurface(level, posXZ);

            level.setBlockAndUpdate(
                    surface.above(),
                    ModBlocks.LOOT_BOX.get().defaultBlockState()
            );

            ctx.addLootChest(surface.above());
        }
    }

    /**
     * 退出战斗时删除战利品箱
     */
    public static void clear(ServerLevel level, BattleContext ctx) {

        for (BlockPos pos : ctx.getLootChests()) {
            if (level.getBlockState(pos).is(ModBlocks.LOOT_BOX.get())) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }

        ctx.getLootChests().clear();
    }

    /* ---------------- 工具 ---------------- */

    private static BlockPos findSurface(ServerLevel level, BlockPos start) {
        BlockPos pos = start;
        while (pos.getY() > level.getMinBuildHeight()
                && level.getBlockState(pos).isAir()) {
            pos = pos.below();
        }
        return pos;
    }
}
