package com.circostudio.pacman.maze;

import com.circostudio.pacman.GameConfig;
import com.circostudio.pacman.graph.Graph;
import com.circostudio.pacman.graph.Node;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pipeline: ghost-house stamp → recursive backtracking → local braid → BFS validation.
 * Regenerates with a derived seed if the map has islands.
 */
public final class MazeGenerator {
    private static final int[][] STEP = {{2, 0}, {-2, 0}, {0, 2}, {0, -2}};

    private MazeGenerator() {
    }

    public static Maze generate() {
        return generate(System.nanoTime());
    }

    public static Maze generate(long seed) {
        for (int attempt = 0; attempt < GameConfig.MAX_GENERATE_ATTEMPTS; attempt++) {
            long used = seed + (long) attempt * 1_000_003L;
            Maze maze = tryGenerate(used);
            if (maze != null) {
                return maze;
            }
        }
        throw new IllegalStateException("Could not generate a connected maze after "
                + GameConfig.MAX_GENERATE_ATTEMPTS + " attempts (seed=" + seed + ")");
    }

    private static Maze tryGenerate(long seed) {
        int width = GameConfig.MAZE_WIDTH;
        int height = GameConfig.MAZE_HEIGHT;
        TileType[][] tiles = new TileType[height][width];
        boolean[][] locked = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = TileType.WALL;
            }
        }
        GhostHouseStamp house = GhostHouseStamp.apply(tiles, locked);
        Random rng = new Random(seed);
        Node spawn = new Node(width / 2, height - 2);
        if ((spawn.x & 1) == 0) {
            spawn = new Node(spawn.x + 1, spawn.y);
        }
        if ((spawn.y & 1) == 0) {
            spawn = new Node(spawn.x, spawn.y - 1);
        }
        recursiveBacktrack(tiles, locked, spawn.x, spawn.y, rng);
        ensureGateAccess(tiles, house.gate);
        BraidPostProcess.apply(tiles, locked, rng);
        ensureGateAccess(tiles, house.gate);
        if (!MazeValidator.isValid(tiles, spawn, house.gate, house.houseCenter)) {
            return null;
        }
        PelletPlacer.place(tiles, spawn, house.houseCenter);
        Graph playerGraph = Graph.fromTiles(tiles, TileType::playerWalkable);
        Graph ghostGraph = Graph.fromTiles(tiles, TileType::ghostWalkable);
        List<Node> ghostSpawns = ghostSpawns(tiles, house);
        return new Maze(tiles, playerGraph, ghostGraph, spawn, house.gate, ghostSpawns, seed);
    }

    static void recursiveBacktrack(TileType[][] tiles, boolean[][] locked, int x, int y, Random rng) {
        tiles[y][x] = TileType.PATH;
        List<int[]> dirs = new ArrayList<>(List.of(STEP));
        Collections.shuffle(dirs, rng);
        int width = tiles[0].length;
        int height = tiles.length;
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (nx <= 0 || ny <= 0 || nx >= width - 1 || ny >= height - 1) {
                continue;
            }
            if (locked[ny][nx] || locked[y + dir[1] / 2][x + dir[0] / 2]) {
                continue;
            }
            if (tiles[ny][nx] != TileType.WALL) {
                continue;
            }
            tiles[y + dir[1] / 2][x + dir[0] / 2] = TileType.PATH;
            recursiveBacktrack(tiles, locked, nx, ny, rng);
        }
    }

    private static void ensureGateAccess(TileType[][] tiles, Node gate) {
        int x = gate.x;
        int y = gate.y - 1;
        if (y > 0 && !tiles[y][x].isCorridor() && tiles[y][x] != TileType.GATE) {
            tiles[y][x] = TileType.PATH;
        }
    }

    private static List<Node> ghostSpawns(TileType[][] tiles, GhostHouseStamp house) {
        List<Node> spawns = new ArrayList<>();
        for (int y = house.originY; y < house.originY + GhostHouseStamp.HOUSE_HEIGHT; y++) {
            for (int x = house.originX; x < house.originX + GhostHouseStamp.HOUSE_WIDTH; x++) {
                if (tiles[y][x] == TileType.HOUSE) {
                    spawns.add(new Node(x, y));
                }
            }
        }
        spawns.sort((a, b) -> Integer.compare(a.y, b.y) != 0 ? Integer.compare(a.y, b.y) : Integer.compare(a.x, b.x));
        return spawns;
    }
}
