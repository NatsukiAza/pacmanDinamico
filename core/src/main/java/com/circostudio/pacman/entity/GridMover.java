package com.circostudio.pacman.entity;

import com.circostudio.pacman.maze.Maze;

/** Grid-locked movement with a one-turn input buffer, used by Pac-Man and ghosts. */
public final class GridMover {
    public static final float CENTER_EPS = 0.04f;

    public int cellX;
    public int cellY;
    public float x;
    public float y;
    public Direction direction = Direction.NONE;
    public Direction buffered = Direction.NONE;

    public GridMover(float x, float y) {
        place(Math.round(x), Math.round(y));
    }

    public int tileX() {
        return cellX;
    }

    public int tileY() {
        return cellY;
    }

    public boolean atCenter() {
        return Math.abs(x - cellX) <= CENTER_EPS && Math.abs(y - cellY) <= CENTER_EPS;
    }

    public void snapToCenter() {
        x = cellX;
        y = cellY;
    }

    public void place(int tileX, int tileY) {
        cellX = tileX;
        cellY = tileY;
        x = tileX;
        y = tileY;
        direction = Direction.NONE;
        buffered = Direction.NONE;
    }

    public void update(float dt, float tilesPerSecond, Maze maze, WalkCheck walk) {
        float remaining = tilesPerSecond * Math.max(0f, dt);
        int guard = 0;
        while (remaining > 0.0001f && guard++ < 6) {
            if (buffered != Direction.NONE && buffered == direction.reverse() && canWalk(maze, walk, buffered)) {
                direction = buffered;
            }
            if (atCenter()) {
                x = cellX;
                y = cellY;
                if (canWalk(maze, walk, buffered)) {
                    direction = buffered;
                } else if (!canWalk(maze, walk, direction)) {
                    direction = Direction.NONE;
                    break;
                }
            }
            if (direction == Direction.NONE || !canWalk(maze, walk, direction)) {
                if (atCenter()) {
                    direction = Direction.NONE;
                }
                break;
            }
            float targetX = cellX + direction.dx;
            float targetY = cellY + direction.dy;
            float dist = Math.abs(targetX - x) + Math.abs(targetY - y);
            float step = Math.min(remaining, dist);
            x += direction.dx * step;
            y += direction.dy * step;
            remaining -= step;
            if (step >= dist - 0.0001f) {
                cellX += direction.dx;
                cellY += direction.dy;
                x = cellX;
                y = cellY;
            }
        }
    }

    public static boolean canWalk(Maze maze, WalkCheck walk, Direction dir) {
        if (dir == Direction.NONE) {
            return false;
        }
        return walk.allowed(maze, dir);
    }

    @FunctionalInterface
    public interface WalkCheck {
        boolean allowed(Maze maze, Direction dir);
    }
}
