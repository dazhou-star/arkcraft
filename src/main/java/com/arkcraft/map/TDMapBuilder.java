package com.arkcraft.map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class TDMapBuilder {

    public static TDMap build(Level level, BlockPos origin, int radius) {

        TDMap map = new TDMap();

        // 已确认的地图平面方块
        Set<BlockPos> planeBlocks = new HashSet<>();
        planeBlocks.add(origin);

        // ① 扫描单位地块
        for (int tx = -radius; tx <= radius; tx++) {
            for (int tz = -radius; tz <= radius; tz++) {

                TilePos tilePos = new TilePos(tx, tz);
                BlockPos centerXZ = getTileCenter(origin, tx, tz);

                BlockPos surface = findSurface(level, centerXZ);
                int centerY = surface.getY();

                TDTile tile = new TDTile(tilePos, surface, centerY);
                map.addTile(tile);

                // 扫描 3×3，登记平面方块
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos p = surface.offset(dx, 0, dz);
                        if (isPlaneBlock(level, p, planeBlocks, origin)) {
                            planeBlocks.add(p);
                        }
                    }
                }
            }
        }

        // ② 地面地块
        for (TDTile tile : map.allTiles()) {
            if (isGroundTile(tile, planeBlocks, origin)) {
                tile.type = TileType.GROUND;
            }
        }

        // ③ 高台地块
        for (TDTile tile : map.allTiles()) {
            if (tile.type != TileType.GROUND && hasAdjacentGround(map, tile)) {
                tile.type = TileType.HIGH;
            }
        }

        // ④ 部署条件（高度差）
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

        if (!level.getBlockState(pos.above()).isAir()) {
            return false;
        }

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

    private static boolean hasAdjacentGround(TDMap map, TDTile tile) {

        int x = tile.pos.x();
        int z = tile.pos.z();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;

                TDTile other = map.get(new TilePos(x + dx, z + dz));
                if (other != null && other.type == TileType.GROUND) {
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
