package com.circostudio.pacman.sim;

import com.circostudio.pacman.GameConfig;
import com.circostudio.pacman.entity.Direction;
import com.circostudio.pacman.entity.Ghost;
import com.circostudio.pacman.entity.GhostState;
import com.circostudio.pacman.entity.Player;
import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.maze.Maze;
import com.circostudio.pacman.maze.Maze.PelletEat;
import com.circostudio.pacman.maze.MazeGenerator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Owns arcade rules: score, lives, rounds, frightened timer, and when the maze
 * regenerates. Does not know how anything is drawn.
 */
public final class GameSession {
    public enum Phase {
        INTRO,
        PLAYING,
        DYING,
        GAME_OVER
    }

    private Maze maze;
    private Player player;
    private final List<Ghost> ghosts = new ArrayList<>();
    private final List<ScorePop> pops = new ArrayList<>();
    private final List<SfxEvent> sfx = new ArrayList<>();

    private int score;
    private int lives = GameConfig.START_LIVES;
    private int round = 1;
    private int ghostCombo;
    private float frightenedLeft;
    private float phaseTimer;
    private Phase phase = Phase.INTRO;
    private boolean paused;
    private boolean debugOverlay;
    private long nextSeed;

    public GameSession() {
        this(System.nanoTime());
    }

    public GameSession(long seed) {
        this.nextSeed = seed;
        startRound(false);
    }

    public Maze maze() {
        return maze;
    }

    public Player player() {
        return player;
    }

    public List<Ghost> ghosts() {
        return ghosts;
    }

    public int score() {
        return score;
    }

    public int lives() {
        return lives;
    }

    public int round() {
        return round;
    }

    public Phase phase() {
        return phase;
    }

    public boolean paused() {
        return paused;
    }

    public boolean debugOverlay() {
        return debugOverlay;
    }

    public boolean gameOver() {
        return phase == Phase.GAME_OVER;
    }

    public void togglePause() {
        if (phase == Phase.PLAYING || paused) {
            paused = !paused;
        }
    }

    public void toggleDebug() {
        debugOverlay = !debugOverlay;
    }

    public void bufferInput(Direction direction) {
        if (!paused && (phase == Phase.PLAYING || phase == Phase.INTRO)) {
            player.buffer(direction);
        }
    }

    public List<ScorePop> pops() {
        return pops;
    }

    public List<SfxEvent> drainSfx() {
        List<SfxEvent> copy = List.copyOf(sfx);
        sfx.clear();
        return copy;
    }

    public void update(float dt) {
        Iterator<ScorePop> it = pops.iterator();
        while (it.hasNext()) {
            ScorePop pop = it.next();
            pop.age += dt;
            if (pop.age > 0.7f) {
                it.remove();
            }
        }
        if (paused || phase == Phase.GAME_OVER) {
            return;
        }
        if (phase == Phase.INTRO || phase == Phase.DYING) {
            phaseTimer -= dt;
            if (phaseTimer <= 0f) {
                if (phase == Phase.DYING) {
                    lives--;
                    if (lives <= 0) {
                        phase = Phase.GAME_OVER;
                        return;
                    }
                    resetPositions();
                }
                phase = Phase.PLAYING;
            }
            return;
        }

        float multiplier = GameConfig.speedMultiplier(round);
        player.update(dt, GameConfig.PLAYER_SPEED * multiplier, maze);
        Node playerTile = new Node(player.mover.tileX(), player.mover.tileY());
        for (Ghost ghost : ghosts) {
            ghost.update(dt, multiplier, maze, playerTile);
        }

        eatPellets();
        resolveCollisions();

        if (frightenedLeft > 0f) {
            frightenedLeft -= dt;
            if (frightenedLeft <= 0f) {
                frightenedLeft = 0f;
                ghostCombo = 0;
                for (Ghost ghost : ghosts) {
                    ghost.endFrightened();
                }
            }
        }
        if (maze.remainingPellets() <= 0 && phase == Phase.PLAYING) {
            round++;
            startRound(true);
        }
    }

    private void eatPellets() {
        PelletEat eat = maze.eatAt(player.mover.tileX(), player.mover.tileY());
        if (eat == PelletEat.NONE) {
            return;
        }
        if (eat == PelletEat.DOT) {
            score += GameConfig.SCORE_DOT;
            pops.add(new ScorePop(player.mover.x, player.mover.y, "+" + GameConfig.SCORE_DOT));
            sfx.add(SfxEvent.EAT_DOT);
        } else {
            score += GameConfig.SCORE_POWER;
            pops.add(new ScorePop(player.mover.x, player.mover.y, "+" + GameConfig.SCORE_POWER));
            sfx.add(SfxEvent.EAT_POWER);
            frightenedLeft = GameConfig.frightenedSeconds(round);
            ghostCombo = 0;
            for (Ghost ghost : ghosts) {
                ghost.frighten();
            }
        }
    }

    private void resolveCollisions() {
        for (Ghost ghost : ghosts) {
            float dx = ghost.mover.x - player.mover.x;
            float dy = ghost.mover.y - player.mover.y;
            if (dx * dx + dy * dy > 0.42f * 0.42f) {
                continue;
            }
            if (ghost.state == GhostState.EATEN) {
                continue;
            }
            if (ghost.state == GhostState.FRIGHTENED) {
                int gained = GameConfig.SCORE_GHOST_BASE << ghostCombo;
                ghostCombo = Math.min(ghostCombo + 1, 3);
                score += gained;
                pops.add(new ScorePop(ghost.mover.x, ghost.mover.y, "+" + gained));
                sfx.add(SfxEvent.EAT_GHOST);
                ghost.eaten();
            } else {
                sfx.add(SfxEvent.DEATH);
                phase = Phase.DYING;
                phaseTimer = GameConfig.DEATH_FREEZE_SECONDS;
                return;
            }
        }
    }

    private void startRound(boolean regenerated) {
        maze = MazeGenerator.generate(nextSeed);
        nextSeed = maze.seed() + 97_531L;
        player = new Player(maze.playerSpawn().x, maze.playerSpawn().y);
        ghosts.clear();
        int count = GameConfig.ghostCountForRound(round);
        List<Node> homes = maze.ghostSpawns();
        Node home = homes.isEmpty() ? maze.gate() : homes.get(homes.size() / 2);
        for (int i = 0; i < count; i++) {
            Node spawn = homes.get(i % homes.size());
            ghosts.add(new Ghost(i, spawn.x, spawn.y, home, maze.seed()));
        }
        frightenedLeft = 0f;
        ghostCombo = 0;
        paused = false;
        phase = Phase.INTRO;
        phaseTimer = GameConfig.ROUND_INTRO_SECONDS;
        if (regenerated) {
            sfx.add(SfxEvent.ROUND);
        }
    }

    private void resetPositions() {
        player.respawn(maze.playerSpawn().x, maze.playerSpawn().y);
        List<Node> homes = maze.ghostSpawns();
        for (int i = 0; i < ghosts.size(); i++) {
            Node spawn = homes.get(i % homes.size());
            ghosts.get(i).respawn(spawn.x, spawn.y);
        }
        frightenedLeft = 0f;
        ghostCombo = 0;
    }
}
