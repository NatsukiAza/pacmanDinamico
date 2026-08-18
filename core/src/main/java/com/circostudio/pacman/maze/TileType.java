package com.circostudio.pacman.maze;

public enum TileType {
    WALL,
    PATH,
    HOUSE,
    GATE,
    DOT,
    POWER;

    public boolean playerWalkable() {
        return this == PATH || this == DOT || this == POWER;
    }

    public boolean ghostWalkable() {
        return this != WALL;
    }

    public boolean isPellet() {
        return this == DOT || this == POWER;
    }

    public boolean isCorridor() {
        return this == PATH || this == DOT || this == POWER;
    }
}
