package com.circostudio.pacman.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Breadth-first search over {@link Graph}. Used to validate mazes and to steer ghosts. */
public final class Pathfinder {
    private Pathfinder() {
    }

    public static Set<Node> reachable(Graph graph, Node start) {
        Set<Node> seen = new HashSet<>();
        if (start == null || !graph.contains(start)) {
            return seen;
        }
        ArrayDeque<Node> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            Node current = queue.removeFirst();
            for (Node next : graph.neighbors(current)) {
                if (seen.add(next)) {
                    queue.addLast(next);
                }
            }
        }
        return seen;
    }

    /**
     * Shortest path from start to goal, inclusive. Empty if unreachable or either
     * endpoint is missing.
     */
    public static List<Node> bfs(Graph graph, Node start, Node goal) {
        if (start == null || goal == null || !graph.contains(start) || !graph.contains(goal)) {
            return List.of();
        }
        if (start.equals(goal)) {
            return List.of(start);
        }
        ArrayDeque<Node> queue = new ArrayDeque<>();
        Map<Node, Node> cameFrom = new HashMap<>();
        Set<Node> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            Node current = queue.removeFirst();
            for (Node next : graph.neighbors(current)) {
                if (!seen.add(next)) {
                    continue;
                }
                cameFrom.put(next, current);
                if (next.equals(goal)) {
                    return reconstruct(cameFrom, start, next);
                }
                queue.addLast(next);
            }
        }
        return List.of();
    }

    public static Node nextStep(Graph graph, Node start, Node goal) {
        List<Node> path = bfs(graph, start, goal);
        if (path.size() < 2) {
            return start;
        }
        return path.get(1);
    }

    private static List<Node> reconstruct(Map<Node, Node> cameFrom, Node start, Node goal) {
        List<Node> path = new ArrayList<>();
        Node cursor = goal;
        path.add(cursor);
        while (!cursor.equals(start)) {
            cursor = cameFrom.get(cursor);
            if (cursor == null) {
                return List.of();
            }
            path.add(cursor);
        }
        Collections.reverse(path);
        return path;
    }
}
