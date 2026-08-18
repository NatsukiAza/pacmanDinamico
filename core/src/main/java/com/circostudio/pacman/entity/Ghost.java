package com.circostudio.pacman.entity;

import com.circostudio.pacman.GameConfig;
import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.graph.Pathfinder;
import com.circostudio.pacman.maze.Maze;
import com.circostudio.pacman.maze.TileType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class Ghost {
    public static final int[][] COLORS = {
            {0xff2222ff, 0xff8888ff},
            {0xff88ccff, 0xffcceeff},
            {0x22ddddff, 0xaaeeffff},
            {0xffaa22ff, 0xffdd88ff}
    };

    public final int index;
    public final GridMover mover;
    public GhostState state = GhostState.CHASE;
    public List<Node> debugPath = List.of();

    private final Random rng;
    private final Node home;

    public Ghost(int index, int tileX, int tileY, Node home, long seed) {
        this.index = index;
        this.mover = new GridMover(tileX, tileY);
        this.home = home;
        this.rng = new Random(seed + index * 31L);
    }

    public void respawn(int tileX, int tileY) {
        mover.place(tileX, tileY);
        state = GhostState.CHASE;
        debugPath = List.of();
    }

    public void frighten() {
        if (state != GhostState.EATEN) {
            state = GhostState.FRIGHTENED;
            mover.direction = mover.direction.reverse();
        }
    }

    public void eaten() {
        state = GhostState.EATEN;
    }

    public void endFrightened() {
        if (state == GhostState.FRIGHTENED) {
            state = GhostState.CHASE;
        }
    }

    public void update(float dt, float multiplier, Maze maze, Node playerTile) {
        float speed = switch (state) {
            case CHASE -> GameConfig.GHOST_SPEED * multiplier;
            case FRIGHTENED -> GameConfig.FRIGHTENED_SPEED;
            case EATEN -> GameConfig.EATEN_SPEED;
        };
        if (state == GhostState.EATEN && mover.tileX() == home.x && mover.tileY() == home.y) {
            state = GhostState.CHASE;
        }
        chooseDirection(maze, playerTile);
        mover.update(dt, speed, maze, (m, dir) ->
                m.ghostWalkable(mover.tileX() + dir.dx, mover.tileY() + dir.dy));
    }

    private void chooseDirection(Maze maze, Node playerTile) {
        Node here = new Node(mover.tileX(), mover.tileY());
        Node goal = target(maze, playerTile);
        if (state == GhostState.FRIGHTENED && !inHouse(maze)) {
            debugPath = List.of(here);
            mover.buffered = randomTurn(maze);
            return;
        }
        List<Node> path = Pathfinder.bfs(maze.ghostGraph(), here, goal);
        debugPath = path;
        if (path.size() >= 2) {
            mover.buffered = toDirection(here, path.get(1));
        } else if (mover.direction == Direction.NONE) {
            mover.buffered = randomTurn(maze);
        }
    }

    private Node target(Maze maze, Node playerTile) {
        if (state == GhostState.EATEN) {
            return home;
        }
        if (inHouse(maze)) {
            return maze.ghostExit();
        }
        return playerTile;
    }

    private boolean inHouse(Maze maze) {
        TileType tile = maze.tile(mover.tileX(), mover.tileY());
        return tile == TileType.HOUSE || tile == TileType.GATE;
    }

    private Direction randomTurn(Maze maze) {
        List<Direction> options = new ArrayList<>();
        for (Direction dir : List.of(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)) {
            if (!maze.ghostWalkable(mover.tileX() + dir.dx, mover.tileY() + dir.dy)) {
                continue;
            }
            if (dir == mover.direction.reverse() && mover.direction != Direction.NONE) {
                continue;
            }
            options.add(dir);
        }
        if (options.isEmpty()) {
            return mover.direction.reverse();
        }
        return options.get(rng.nextInt(options.size()));
    }

    private static Direction toDirection(Node from, Node to) {
        int dx = to.x - from.x;
        int dy = to.y - from.y;
        if (dx > 0) {
            return Direction.RIGHT;
        }
        if (dx < 0) {
            return Direction.LEFT;
        }
        if (dy > 0) {
            return Direction.DOWN;
        }
        if (dy < 0) {
            return Direction.UP;
        }
        return Direction.NONE;
    }
}
