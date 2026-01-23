package com.arkcraft.client;

import com.arkcraft.map.TDMap;
import javax.annotation.Nullable;

public class ClientBattleState {

    private static TDMap currentMap = null;

    /* -------- 状态切换 -------- */

    public static void enterBattle(TDMap map) {
        currentMap = map;
    }

    public static void leaveBattle() {
        currentMap = null;
    }

    /* -------- 查询 -------- */

    public static boolean isInBattle() {
        return currentMap != null;
    }

    @Nullable
    public static TDMap getCurrentMap() {
        return currentMap;
    }
}
