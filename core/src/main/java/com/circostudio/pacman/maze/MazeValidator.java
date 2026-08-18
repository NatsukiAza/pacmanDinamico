package com.circostudio.pacman.maze;

import com.circostudio.pacman.graph.Graph;
import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.graph.Pathfinder;

import java.util.Set;

/** BFS from player spawn: every corridor must be reachable; ghosts must reach the spawn. */
public final class MazeValidator {
    private MazeValidator() {
    }

    public static boolean isValid(TileType[][] tiles, Node playerSpawn, Node gate, Node houseCenter) {
        Graph playerGraph = Graph.fromTiles(tiles, TileType::playerWalkable);
        Graph ghostGraph = Graph.fromTiles(tiles, TileType::ghostWalkable);
        if (!playerGraph.contains(playerSpawn) || !ghostGraph.contains(gate) || !ghostGraph.contains(houseCenter)) {
            return false;
        }
        Set<Node> reachable = Pathfinder.reachable(playerGraph, playerSpawn);
        if (reachable.size() != playerGraph.nodeCount()) {
            return false;
        }
        Set<Node> ghostReach = Pathfinder.reachable(ghostGraph, houseCenter);
        if (!ghostReach.contains(playerSpawn) || !ghostReach.contains(gate)) {
            return false;
        }
        int height = tiles.length;
        int width = tiles[0].length;
        boolean gateTouchesCorridor = false;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : dirs) {
            int nx = gate.x + dir[0];
            int ny = gate.y + dir[1];
            if (nx < 0 || ny < 0 || nx >= width || ny >= height) {
                continue;
            }
            if (tiles[ny][nx].isCorridor()) {
                gateTouchesCorridor = true;
                break;
            }
        }
        return gateTouchesCorridor;
    }
}
