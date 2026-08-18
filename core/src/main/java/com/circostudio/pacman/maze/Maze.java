package com.circostudio.pacman.maze;

import com.circostudio.pacman.graph.Graph;
import com.circostudio.pacman.graph.Node;

import java.util.ArrayList;
import java.util.List;

/** Grid + connectivity. Renderer reads this; it does not generate it. */
public final class Maze {
    private final TileType[][] tiles;
    private final Graph playerGraph;
    private final Graph ghostGraph;
    private final Node playerSpawn;
    private final Node gate;
    private final List<Node> ghostSpawns;
    private final long seed;
    private int remainingPellets;

    Maze(TileType[][] tiles, Graph playerGraph, Graph ghostGraph, Node playerSpawn, Node gate,
         List<Node> ghostSpawns, long seed) {
        this.tiles = tiles;
        this.playerGraph = playerGraph;
        this.ghostGraph = ghostGraph;
        this.playerSpawn = playerSpawn;
        this.gate = gate;
        this.ghostSpawns = List.copyOf(ghostSpawns);
        this.seed = seed;
        this.remainingPellets = countPellets();
    }

    public int width() {
        return tiles[0].length;
    }

    public int height() {
        return tiles.length;
    }

    public TileType tile(int x, int y) {
        if (!inBounds(x, y)) {
            return TileType.WALL;
        }
        return tiles[y][x];
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width() && y < height();
    }

    public boolean playerWalkable(int x, int y) {
        return tile(x, y).playerWalkable();
    }

    public boolean ghostWalkable(int x, int y) {
        return tile(x, y).ghostWalkable();
    }

    public Graph playerGraph() {
        return playerGraph;
    }

    public Graph ghostGraph() {
        return ghostGraph;
    }

    public Node playerSpawn() {
        return playerSpawn;
    }

    public Node gate() {
        return gate;
    }

    public List<Node> ghostSpawns() {
        return ghostSpawns;
    }

    /** First corridor tile outside the gate; ghosts path here until they leave the house. */
    public Node ghostExit() {
        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            int x = gate.x + dir[0];
            int y = gate.y + dir[1];
            if (tile(x, y).isCorridor()) {
                return new Node(x, y);
            }
        }
        return gate;
    }

    public long seed() {
        return seed;
    }

    public int remainingPellets() {
        return remainingPellets;
    }

    public PelletEat eatAt(int x, int y) {
        TileType type = tile(x, y);
        if (!type.isPellet()) {
            return PelletEat.NONE;
        }
        tiles[y][x] = TileType.PATH;
        remainingPellets--;
        return type == TileType.POWER ? PelletEat.POWER : PelletEat.DOT;
    }

    public List<Node> corridorNodes() {
        List<Node> nodes = new ArrayList<>();
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                if (tiles[y][x].isCorridor() || tiles[y][x] == TileType.GATE || tiles[y][x] == TileType.HOUSE) {
                    nodes.add(new Node(x, y));
                }
            }
        }
        return nodes;
    }

    private int countPellets() {
        int count = 0;
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                if (tiles[y][x].isPellet()) {
                    count++;
                }
            }
        }
        return count;
    }

    public enum PelletEat {
        NONE,
        DOT,
        POWER
    }
}
