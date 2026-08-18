package com.circostudio.pacman.maze;

import com.circostudio.pacman.graph.Node;

/** Prefab ghost house stamped in the maze center before recursive carving. */
public final class GhostHouseStamp {
    public static final int HOUSE_WIDTH = 7;
    public static final int HOUSE_HEIGHT = 5;

    public final int originX;
    public final int originY;
    public final Node gate;
    public final Node houseCenter;

    private GhostHouseStamp(int originX, int originY, Node gate, Node houseCenter) {
        this.originX = originX;
        this.originY = originY;
        this.gate = gate;
        this.houseCenter = houseCenter;
    }

    public static GhostHouseStamp apply(TileType[][] tiles, boolean[][] locked) {
        int height = tiles.length;
        int width = tiles[0].length;
        int originX = (width - HOUSE_WIDTH) / 2;
        int originY = (height - HOUSE_HEIGHT) / 2;
        for (int y = 0; y < HOUSE_HEIGHT; y++) {
            for (int x = 0; x < HOUSE_WIDTH; x++) {
                int gx = originX + x;
                int gy = originY + y;
                locked[gy][gx] = true;
                boolean edge = x == 0 || y == 0 || x == HOUSE_WIDTH - 1 || y == HOUSE_HEIGHT - 1;
                tiles[gy][gx] = edge ? TileType.WALL : TileType.HOUSE;
            }
        }
        int gateX = originX + HOUSE_WIDTH / 2;
        int gateY = originY;
        tiles[gateY][gateX] = TileType.GATE;
        Node center = new Node(originX + HOUSE_WIDTH / 2, originY + HOUSE_HEIGHT / 2);
        return new GhostHouseStamp(originX, originY, new Node(gateX, gateY), center);
    }

    public boolean contains(int x, int y) {
        return x >= originX && x < originX + HOUSE_WIDTH
                && y >= originY && y < originY + HOUSE_HEIGHT;
    }
}
