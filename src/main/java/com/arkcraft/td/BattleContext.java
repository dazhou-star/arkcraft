package com.arkcraft.td;

import com.arkcraft.map.TDMap;
import net.minecraft.core.BlockPos;

import java.util.UUID;

public class BattleContext {

    public final UUID playerId;
    public final BlockPos origin;

    private TDMap map;

    public BattleContext(UUID playerId, BlockPos origin) {
        this.playerId = playerId;
        this.origin = origin;
    }

    /* -------- TDMap -------- */

    public void setMap(TDMap map) {
        this.map = map;
    }

    public TDMap getMap() {
        return map;
    }
}
