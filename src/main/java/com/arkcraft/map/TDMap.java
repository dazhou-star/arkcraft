package com.arkcraft.map;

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
}
