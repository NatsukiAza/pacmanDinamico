package com.circostudio.pacman;

/** Tunable arcade numbers. Independent of rendering. */
public final class GameConfig {
    public static final int MAZE_WIDTH = 19;
    public static final int MAZE_HEIGHT = 21;
    public static final int MAX_GENERATE_ATTEMPTS = 48;
    public static final int START_LIVES = 3;
    public static final int MAX_GHOSTS = 4;
    public static final int POWER_PELLETS = 4;

    public static final float PLAYER_SPEED = 8.5f;
    public static final float GHOST_SPEED = 7.2f;
    public static final float FRIGHTENED_SPEED = 5.0f;
    public static final float EATEN_SPEED = 11f;

    public static final float BASE_FRIGHTENED_SECONDS = 6.0f;
    public static final float MIN_FRIGHTENED_SECONDS = 2.0f;
    public static final float SPEED_GROWTH = 0.08f;
    public static final float FRIGHTENED_DECAY = 0.85f;

    public static final int SCORE_DOT = 10;
    public static final int SCORE_POWER = 50;
    public static final int SCORE_GHOST_BASE = 200;

    public static final float DEATH_FREEZE_SECONDS = 0.7f;
    public static final float ROUND_INTRO_SECONDS = 0.2f;
    public static final float MAX_FRAME_SECONDS = 0.05f;

    private GameConfig() {
    }

    public static int ghostCountForRound(int round) {
        return Math.min(MAX_GHOSTS, Math.max(1, round));
    }

    public static float speedMultiplier(int round) {
        int extra = Math.max(0, round - MAX_GHOSTS);
        return 1f + SPEED_GROWTH * extra;
    }

    public static float frightenedSeconds(int round) {
        int extra = Math.max(0, round - MAX_GHOSTS);
        float seconds = BASE_FRIGHTENED_SECONDS;
        for (int i = 0; i < extra; i++) {
            seconds *= FRIGHTENED_DECAY;
        }
        return Math.max(MIN_FRIGHTENED_SECONDS, seconds);
    }
}
