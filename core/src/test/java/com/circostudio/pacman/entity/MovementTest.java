package com.circostudio.pacman.entity;

import com.circostudio.pacman.maze.Maze;
import com.circostudio.pacman.maze.MazeGenerator;
import com.circostudio.pacman.maze.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementTest {
    @Test
    void coversSeveralTilesInOneSecondAtArcadeSpeed() {
        Maze maze = MazeGenerator.generate(1L);
        int x = maze.playerSpawn().x;
        int y = maze.playerSpawn().y;
        GridMover mover = new GridMover(x, y);
        Direction walkable = null;
        for (Direction dir : Direction.values()) {
            if (dir != Direction.NONE && maze.playerWalkable(x + dir.dx, y + dir.dy)) {
                walkable = dir;
                break;
            }
        }
        assertTrue(walkable != null, "spawn should have a corridor neighbor");
        mover.buffered = walkable;
        float traveled = 0f;
        for (int i = 0; i < 60; i++) {
            if (mover.direction == Direction.NONE) {
                for (Direction dir : Direction.values()) {
                    if (dir != Direction.NONE
                            && maze.playerWalkable(mover.tileX() + dir.dx, mover.tileY() + dir.dy)) {
                        mover.buffered = dir;
                        break;
                    }
                }
            }
            float px = mover.x;
            float py = mover.y;
            mover.update(1f / 60f, 8.5f, maze, (m, dir) ->
                    m.playerWalkable(mover.tileX() + dir.dx, mover.tileY() + dir.dy));
            traveled += Math.abs(mover.x - px) + Math.abs(mover.y - py);
        }
        assertTrue(traveled > 6f, "expected arcade speed, traveled=" + traveled);
    }

    @Test
    void ghostLeavesHouseWithinTwoSeconds() {
        Maze maze = MazeGenerator.generate(99L);
        var spawn = maze.ghostSpawns().get(0);
        Ghost ghost = new Ghost(0, spawn.x, spawn.y, maze.ghostSpawns().get(maze.ghostSpawns().size() / 2), 1L);
        var player = maze.playerSpawn();
        for (int i = 0; i < 120; i++) {
            ghost.update(1f / 60f, 1f, maze, player);
        }
        TileType tile = maze.tile(ghost.mover.tileX(), ghost.mover.tileY());
        assertTrue(tile.isCorridor(), "ghost should be in a corridor, was " + tile
                + " at " + ghost.mover.tileX() + "," + ghost.mover.tileY());
    }
}
