package com.arkcraft.map;

import java.util.List;

public record TilePos(int x, int z) {

    /**
     * 四方向邻居（上下左右）
     */
    public List<TilePos> neighbors4() {
        return List.of(
                new TilePos(x + 1, z),
                new TilePos(x - 1, z),
                new TilePos(x, z + 1),
                new TilePos(x, z - 1)
        );
    }

}
