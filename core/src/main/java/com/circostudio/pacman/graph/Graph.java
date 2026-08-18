package com.circostudio.pacman.graph;

import com.circostudio.pacman.maze.TileType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Undirected adjacency list of maze cells. The generator and the ghosts both
 * use this ADT; the renderer is not allowed to own connectivity.
 */
public final class Graph {
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final Map<Node, List<Node>> adjacency = new LinkedHashMap<>();

    public void addNode(Node node) {
        adjacency.computeIfAbsent(node, ignored -> new ArrayList<>());
    }

    public void addEdge(Node a, Node b) {
        if (a.equals(b)) {
            return;
        }
        addNode(a);
        addNode(b);
        if (!adjacency.get(a).contains(b)) {
            adjacency.get(a).add(b);
        }
        if (!adjacency.get(b).contains(a)) {
            adjacency.get(b).add(a);
        }
    }

    public boolean contains(Node node) {
        return adjacency.containsKey(node);
    }

    public List<Node> neighbors(Node node) {
        List<Node> list = adjacency.get(node);
        if (list == null) {
            return List.of();
        }
        return Collections.unmodifiableList(list);
    }

    public Collection<Node> nodes() {
        return Collections.unmodifiableSet(adjacency.keySet());
    }

    public int nodeCount() {
        return adjacency.size();
    }

    public int degree(Node node) {
        List<Node> list = adjacency.get(node);
        return list == null ? 0 : list.size();
    }

    public Node nodeAt(int x, int y) {
        Node probe = new Node(x, y);
        for (Node node : adjacency.keySet()) {
            if (node.equals(probe)) {
                return node;
            }
        }
        return null;
    }

    public static Graph fromTiles(TileType[][] tiles, Predicate<TileType> walkable) {
        int height = tiles.length;
        int width = tiles[0].length;
        Graph graph = new Graph();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!walkable.test(tiles[y][x])) {
                    continue;
                }
                Node from = new Node(x, y);
                graph.addNode(from);
                for (int[] dir : DIRS) {
                    int nx = x + dir[0];
                    int ny = y + dir[1];
                    if (nx < 0 || ny < 0 || nx >= width || ny >= height) {
                        continue;
                    }
                    if (walkable.test(tiles[ny][nx])) {
                        graph.addEdge(from, new Node(nx, ny));
                    }
                }
            }
        }
        return graph;
    }
}
