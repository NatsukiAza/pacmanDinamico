package com.circostudio.pacman.maze;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Turns leftover dead-ends into local loops: each cul-de-sac knocks down one
 * adjacent wall into an existing corridor. Does not tunnel leaf-to-leaf.
 */
public final class BraidPostProcess {
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private BraidPostProcess() {
    }

    public static void apply(TileType[][] tiles, boolean[][] locked, Random rng) {
        int height = tiles.length;
        int width = tiles[0].length;
        List<int[]> deadEnds = new ArrayList<>();
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                if (!tiles[y][x].isCorridor()) {
                    continue;
                }
                if (locked[y][x]) {
                    continue;
                }
                if (passageNeighbors(tiles, x, y) == 1) {
                    deadEnds.add(new int[]{x, y});
                }
            }
        }
        Collections.shuffle(deadEnds, rng);
        for (int[] cell : deadEnds) {
            openLocalLoop(tiles, locked, rng, cell[0], cell[1]);
        }
    }

    private static void openLocalLoop(TileType[][] tiles, boolean[][] locked, Random rng, int x, int y) {
        if (passageNeighbors(tiles, x, y) != 1) {
            return;
        }
        int height = tiles.length;
        int width = tiles[0].length;
        List<int[]> options = new ArrayList<>();
        for (int[] dir : DIRS) {
            int wx = x + dir[0];
            int wy = y + dir[1];
            int ox = x + dir[0] * 2;
            int oy = y + dir[1] * 2;
            if (ox <= 0 || oy <= 0 || ox >= width - 1 || oy >= height - 1) {
                continue;
            }
            if (locked[wy][wx] || locked[oy][ox]) {
                continue;
            }
            if (tiles[wy][wx] != TileType.WALL) {
                continue;
            }
            if (!tiles[oy][ox].isCorridor()) {
                continue;
            }
            options.add(new int[]{wx, wy});
        }
        if (options.isEmpty()) {
            return;
        }
        int[] wall = options.get(rng.nextInt(options.size()));
        tiles[wall[1]][wall[0]] = TileType.PATH;
    }

    private static int passageNeighbors(TileType[][] tiles, int x, int y) {
        int count = 0;
        for (int[] dir : DIRS) {
            TileType type = tiles[y + dir[1]][x + dir[0]];
            if (type.isCorridor() || type == TileType.GATE) {
                count++;
            }
        }
        return count;
    }
}
