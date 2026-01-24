package com.arkcraft.map;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class TDMap {

    private final Map<TilePos, TDTile> tiles = new HashMap<>();

    public TDTile get(TilePos pos) {
        return tiles.get(pos);
    }

    public void addTile(TDTile tile) {
        tiles.put(tile.pos, tile);
    }

    public Collection<TDTile> allTiles() {
        return tiles.values();
    }

    @Nullable
    public TDTile getTile(TilePos pos) {
        return tiles.get(pos);
    }

    /* ================= 新增 ================= */

    /**
     * 敌人是否可以走到这个单位地块
     * 规则：只有 GROUND 类型的地块可走
     */
    public boolean isWalkable(TilePos pos) {
        TDTile tile = tiles.get(pos);
        if (tile == null) return false;
        return tile.type == TileType.GROUND;
    }

    /**
     * 世界坐标 → 单位地块坐标
     * 每个单位地块 3×3 方块
     */
    public static TilePos toTilePos(net.minecraft.core.BlockPos pos) {
        int tileX = pos.getX() / 3;
        int tileZ = pos.getZ() / 3;
        return new TilePos(tileX, tileZ);
    }

    public static BlockPos tileToBlockPos(TilePos tile) {
        // 每个单位地块 3x3，取中心
        int x = tile.x() * 3 + 1; // +1 保证在中心
        int z = tile.z() * 3 + 1;
        int y = 0; // Y 高度暂时用 0 或者用 spawnPos.getY()，之后可以优化
        return new BlockPos(x, y, z);
    }

}
