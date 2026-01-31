package com.arkcraft.map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class TDMapBuilder {

    public static TDMap build(Level level, BlockPos origin, int radius) {

        TDMap map = new TDMap();

        /* ================= 第 0 步：收集候选平面方块 ================= */

        // 所有 tile 的 3×3 surface，只收集，不判定
        Set<BlockPos> candidatePlane = new HashSet<>();

        // 已确认的地图平面方块（最终稳定集合）
        Set<BlockPos> planeBlocks = new HashSet<>();
        planeBlocks.add(origin);

        /* ================= 第 1 步：扫描单位地块 ================= */

        for (int tx = -radius; tx <= radius; tx++) {
            for (int tz = -radius; tz <= radius; tz++) {

                TilePos tilePos = new TilePos(tx, tz);
                BlockPos centerXZ = getTileCenter(origin, tx, tz);

                BlockPos surface = findSurface(level, centerXZ);
                int centerY = surface.getY();

                TDTile tile = new TDTile(tilePos, surface, centerY);
                map.addTile(tile);

                // 只登记候选平面（不做传播）
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        candidatePlane.add(surface.offset(dx, 0, dz));
                    }
                }
            }
        }

        /* ================= 第 2 步：平面传播（直到收敛） ================= */

        boolean changed;
        do {
            changed = false;

            for (BlockPos p : candidatePlane) {
                if (!planeBlocks.contains(p)
                        && isPlaneBlock(level, p, planeBlocks, origin)) {

                    planeBlocks.add(p);
                    changed = true;
                }
            }

        } while (changed);

        /* ================= 第 3 步：地面地块 ================= */

        for (TDTile tile : map.allTiles()) {
            if (isGroundTile(tile, planeBlocks, origin)) {
                tile.type = TileType.GROUND;
            }
        }

        /* ================= 第 4 步：高台地块 ================= */

        // ③ 高台地块（必须相邻且更高）
        for (TDTile tile : map.allTiles()) {
            if (tile.type != TileType.GROUND && isHighTile(map, tile)) {
                tile.type = TileType.HIGH;
            }
        }


        /* ================= 第 5 步：部署条件（高度差） ================= */

        for (TDTile tile : map.allTiles()) {
            tile.deployable = checkDeployable(level, tile);
            if (!tile.deployable) {
                tile.type = TileType.INVALID;
            }
        }

        return map;
    }

    /* ---------------- 判定逻辑 ---------------- */

    private static boolean isPlaneBlock(Level level, BlockPos pos,
                                        Set<BlockPos> knownPlane, BlockPos origin) {

        // 上方必须是空气
        if (!level.getBlockState(pos.above()).isAir()) {
            return false;
        }

        // 与 origin 或已有平面 26 邻接
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;

                    BlockPos around = pos.offset(dx, dy, dz);
                    if (around.equals(origin) || knownPlane.contains(around)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isGroundTile(TDTile tile,
                                        Set<BlockPos> planeBlocks,
                                        BlockPos origin) {

        BlockPos c = tile.center;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos p = c.offset(dx, 0, dz);
                if (!(p.equals(origin) || planeBlocks.contains(p))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isHighTile(TDMap map, TDTile tile) {

        int x = tile.pos.x();
        int z = tile.pos.z();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;

                TDTile other = map.get(new TilePos(x + dx, z + dz));
                if (other == null) continue;

                if (other.type == TileType.GROUND
                        && tile.centerY > other.centerY) {
                    return true;
                }
            }
        }
        return false;
    }


    private static boolean checkDeployable(Level level, TDTile tile) {

        int baseY = tile.centerY;
        BlockPos c = tile.center;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;

                BlockPos p = findSurface(level, c.offset(dx, 0, dz));
                if (Math.abs(p.getY() - baseY) > 1) {
                    return false;
                }
            }
        }
        return true;
    }

    /* ---------------- 工具方法 ---------------- */

    private static BlockPos getTileCenter(BlockPos origin, int tileX, int tileZ) {
        int x = origin.getX() + tileX * 3;
        int z = origin.getZ() + tileZ * 3;
        return new BlockPos(x, origin.getY(), z);
    }

    private static BlockPos findSurface(Level level, BlockPos start) {
        BlockPos pos = start;
        while (pos.getY() > level.getMinBuildHeight()
                && level.getBlockState(pos).isAir()) {
            pos = pos.below();
        }
        return pos;
    }
}
