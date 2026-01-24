package com.arkcraft.td.path;

import com.arkcraft.map.TDMap;
import com.arkcraft.map.TilePos;

import java.util.*;

public class PathFinder {

    /**
     * BFS 寻路
     */
    public static List<TilePos> find(TDMap map, TilePos start, TilePos goal) {

        if (start.equals(goal)) return List.of(start);

        Queue<TilePos> open = new ArrayDeque<>();
        Map<TilePos, TilePos> cameFrom = new HashMap<>();
        Set<TilePos> visited = new HashSet<>();

        open.add(start);
        visited.add(start);

        while (!open.isEmpty()) {
            TilePos current = open.poll();

            for (TilePos next : current.neighbors4()) {

                if (visited.contains(next)) continue;
                if (!map.isWalkable(next)) continue;

                visited.add(next);
                cameFrom.put(next, current);

                if (next.equals(goal)) {
                    return reconstructPath(cameFrom, start, goal);
                }

                open.add(next);
            }
        }

        // 找不到路径返回空列表
        return List.of();
    }

    private static List<TilePos> reconstructPath(Map<TilePos, TilePos> cameFrom,
                                                 TilePos start,
                                                 TilePos goal) {
        LinkedList<TilePos> path = new LinkedList<>();
        TilePos cur = goal;

        while (!cur.equals(start)) {
            path.addFirst(cur);
            cur = cameFrom.get(cur);
            if (cur == null) return List.of(); // 防护
        }
        path.addFirst(start);
        return path;
    }
}
