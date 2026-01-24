package com.arkcraft.td.enemy;

import com.arkcraft.map.TDMap;
import com.arkcraft.map.TilePos;
import com.arkcraft.td.BattleContext;
import com.arkcraft.td.path.PathFinder;
import com.arkcraft.td.target.TDTarget;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.UUID;

import static com.arkcraft.map.TDMap.tileToBlockPos;

public class TDEnemy {

    private final UUID id = UUID.randomUUID();

    private BlockPos pos;

    private TDTarget target;
    private List<TilePos> path;
    private int pathIndex = 0;

    private EnemyState state = EnemyState.MOVING;

    /** 阻挡相关 */
    private int blockCost = 1;
    private UUID blockedBy = null; // 干员实体 UUID（先占位）

    public TDEnemy(BlockPos spawnPos) {
        this.pos = spawnPos;
    }

    /* ================= Tick ================= */

    public void tick(BattleContext ctx) {
        if (state == EnemyState.DEAD) return;

        // ① 目标是否有效
        if (target == null || !target.isValid()) {
            reselectTarget(ctx);
            return;
        }

        // ② 被阻挡
        if (state == EnemyState.BLOCKED) {
            if (!isStillBlocked()) {
                unblock();
            }
            return;
        }

        // ③ 是否到达目标
        if (isAtTarget()) {
            onReachTarget(ctx);
            return;
        }

        // ④ 正常移动
        moveAlongPath();
    }

    /* ================= 行为 ================= */

    private void reselectTarget(BattleContext ctx) {
        this.target = TargetSelector.pick(ctx, pos);
        if (target == null) {
            die();
            return;
        }

        this.path = PathFinder.find(
                ctx.getMap(),
                TDMap.toTilePos(pos),
                TDMap.toTilePos(target.getPos())
        );
        this.pathIndex = 0;
        this.state = EnemyState.MOVING;
    }

    private void moveAlongPath() {
        if (path == null || pathIndex >= path.size()) return;

        pos = tileToBlockPos(path.get(pathIndex));
        pathIndex++;
    }

    private void onReachTarget(BattleContext ctx) {
        state = EnemyState.ATTACKING;
        target.onAttacked(this);
    }

    /* ================= 阻挡 ================= */

    public void onBlocked(UUID operatorId) {
        this.blockedBy = operatorId;
        this.state = EnemyState.BLOCKED;
    }

    private boolean isStillBlocked() {
        // 先简化：只判断是否仍被占用
        return blockedBy != null;
    }

    private void unblock() {
        blockedBy = null;
        state = EnemyState.MOVING;
    }

    /* ================= 工具 ================= */

    private boolean isAtTarget() {
        return pos.equals(target.getPos());
    }

    private void die() {
        state = EnemyState.DEAD;
    }

    public BlockPos getPos() {
        return pos;
    }

    public EnemyState getState() {
        return state;
    }

    public int getBlockCost() {
        return blockCost;
    }
}
