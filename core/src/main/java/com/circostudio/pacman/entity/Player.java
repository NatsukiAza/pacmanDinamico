package com.circostudio.pacman.entity;

import com.circostudio.pacman.maze.Maze;

public final class Player {
    public final GridMover mover;

    public Player(int tileX, int tileY) {
        this.mover = new GridMover(tileX, tileY);
    }

    public void respawn(int tileX, int tileY) {
        mover.place(tileX, tileY);
    }

    public void buffer(Direction direction) {
        if (direction != Direction.NONE) {
            mover.buffered = direction;
        }
    }

    public void update(float dt, float speed, Maze maze) {
        mover.update(dt, speed, maze, (m, dir) ->
                m.playerWalkable(mover.tileX() + dir.dx, mover.tileY() + dir.dy));
    }
}
