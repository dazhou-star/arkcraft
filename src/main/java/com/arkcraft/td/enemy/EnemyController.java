package com.arkcraft.td.enemy;

import com.arkcraft.td.BattleContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class EnemyController {

    private final List<TDEnemy> enemies = new ArrayList<>();

    public void add(TDEnemy enemy) {
        enemies.add(enemy);
    }

    public void tickAll(BattleContext ctx) {
        Iterator<TDEnemy> it = enemies.iterator();
        while (it.hasNext()) {
            TDEnemy enemy = it.next();
            enemy.tick(ctx);

            if (enemy.getState() == EnemyState.DEAD) {
                it.remove();
            }
        }
    }

    public List<TDEnemy> getAll() {
        return enemies;
    }
}
