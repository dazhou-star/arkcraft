package com.arkcraft.td;

import com.arkcraft.map.TDMap;
import com.arkcraft.td.target.TDTarget;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class BattleContext {

    public final UUID playerId;
    public final BlockPos origin;

    private TDMap map;

    /* ================= 新增 ================= */
    /* ================= 战利品箱 ================= */

    private final List<BlockPos> lootChests = new ArrayList<>();

    private final List<TDTarget> targets = new ArrayList<>();
    private final Random random = new Random();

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

    /* -------- Targets -------- */

    public void addTarget(TDTarget target) {
        targets.add(target);
    }

    public List<TDTarget> getTargets() {
        return targets;
    }

    /* -------- Loot -------- */

    public void addLootChest(BlockPos pos) {
        lootChests.add(pos);
    }

    public List<BlockPos> getLootChests() {
        return lootChests;
    }
    /* -------- Random -------- */

    public Random random() {
        return random;
    }
}
