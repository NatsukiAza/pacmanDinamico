package com.circostudio.pacman.maze;

import com.circostudio.pacman.GameConfig;
import com.circostudio.pacman.graph.Node;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Dots on every corridor except spawn; one power pellet per quadrant, far from the house. */
public final class PelletPlacer {
    private PelletPlacer() {
    }

    public static void place(TileType[][] tiles, Node playerSpawn, Node houseCenter) {
        int height = tiles.length;
        int width = tiles[0].length;
        List<Node> corridors = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (tiles[y][x] != TileType.PATH) {
                    continue;
                }
                if (x == playerSpawn.x && y == playerSpawn.y) {
                    continue;
                }
                tiles[y][x] = TileType.DOT;
                corridors.add(new Node(x, y));
            }
        }
        int midX = width / 2;
        int midY = height / 2;
        pickPower(tiles, corridors, houseCenter, 0, midX, 0, midY);
        pickPower(tiles, corridors, houseCenter, midX, width, 0, midY);
        pickPower(tiles, corridors, houseCenter, 0, midX, midY, height);
        pickPower(tiles, corridors, houseCenter, midX, width, midY, height);
        int powers = 0;
        for (Node node : corridors) {
            if (tiles[node.y][node.x] == TileType.POWER) {
                powers++;
            }
        }
        if (powers < GameConfig.POWER_PELLETS) {
            corridors.stream()
                    .filter(n -> tiles[n.y][n.x] == TileType.DOT)
                    .sorted(Comparator.comparingInt((Node n) -> dist2(n, houseCenter)).reversed())
                    .limit(GameConfig.POWER_PELLETS - powers)
                    .forEach(n -> tiles[n.y][n.x] = TileType.POWER);
        }
    }

    private static void pickPower(TileType[][] tiles, List<Node> corridors, Node house,
                                  int x0, int x1, int y0, int y1) {
        corridors.stream()
                .filter(n -> n.x >= x0 && n.x < x1 && n.y >= y0 && n.y < y1)
                .filter(n -> tiles[n.y][n.x] == TileType.DOT)
                .max(Comparator.comparingInt(n -> dist2(n, house)))
                .ifPresent(n -> tiles[n.y][n.x] = TileType.POWER);
    }

    private static int dist2(Node a, Node b) {
        int dx = a.x - b.x;
        int dy = a.y - b.y;
        return dx * dx + dy * dy;
    }
}
