package com.circostudio.pacman.maze;

import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.graph.Pathfinder;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeGeneratorTest {
    @Test
    void generatedMazesAreFullyReachable() {
        for (int i = 0; i < 24; i++) {
            Maze maze = MazeGenerator.generate(1_000_000L + i * 17L);
            Set<Node> reach = Pathfinder.reachable(maze.playerGraph(), maze.playerSpawn());
            assertEquals(maze.playerGraph().nodeCount(), reach.size(), "seed=" + maze.seed());
            assertTrue(maze.remainingPellets() > 10, "seed=" + maze.seed());
            assertTrue(maze.ghostGraph().contains(maze.gate()), "seed=" + maze.seed());
            int powers = 0;
            for (int y = 0; y < maze.height(); y++) {
                for (int x = 0; x < maze.width(); x++) {
                    if (maze.tile(x, y) == TileType.POWER) {
                        powers++;
                    }
                }
            }
            assertEquals(4, powers, "seed=" + maze.seed());
        }
    }
}
