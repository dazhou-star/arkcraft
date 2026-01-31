package com.arkcraft.debug;

import com.arkcraft.map.TDMap;
import com.arkcraft.map.TDTile;
import com.arkcraft.map.TileType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class TDMapDebugPainter {

    public static void paint(Level level, TDMap map) {

        for (TDTile tile : map.allTiles()) {

            // 选择调试方块（原版羊毛）
            var block = switch (tile.type) {
                case GROUND -> Blocks.GREEN_WOOL;
                case HIGH -> Blocks.BLUE_WOOL;
                case INVALID -> Blocks.RED_WOOL;
            };

            BlockPos center = tile.center;

            // 遍历单位地块 3×3
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {

                    BlockPos start = center.offset(dx, 0, dz);

                    // ⭐ 每个方块单独寻找真实地表
                    BlockPos surface = findSurface(level, start);

                    level.setBlockAndUpdate(
                            surface,
                            block.defaultBlockState()
                    );
                }
            }
        }
    }

    /**
     * 与 TDMapBuilder 中一致的地表查找逻辑
     */
    private static BlockPos findSurface(Level level, BlockPos start) {
        BlockPos pos = start;
        while (pos.getY() > level.getMinBuildHeight()
                && level.getBlockState(pos).isAir()) {
            pos = pos.below();
        }
        return pos;
    }
}
