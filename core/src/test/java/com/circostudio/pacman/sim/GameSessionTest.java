package com.circostudio.pacman.sim;

import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.graph.Pathfinder;
import com.circostudio.pacman.maze.Maze;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    @Test
    void roundOneStartsWithOneGhostAndIntro() {
        GameSession session = new GameSession(42L);
        assertEquals(1, session.round());
        assertEquals(1, session.ghosts().size());
        assertEquals(3, session.lives());
        assertEquals(GameSession.Phase.INTRO, session.phase());
        session.update(1f);
        assertEquals(GameSession.Phase.PLAYING, session.phase());
        Node spawn = session.maze().playerSpawn();
        Node ghostHome = session.maze().ghostSpawns().get(0);
        assertFalse(Pathfinder.bfs(session.maze().ghostGraph(), ghostHome, spawn).isEmpty());
    }

    @Test
    void clearingPelletsAdvancesRoundAndAddsGhost() {
        GameSession session = new GameSession(7L);
        session.update(1f);
        Maze maze = session.maze();
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                maze.eatAt(x, y);
            }
        }
        session.update(0.05f);
        assertEquals(2, session.round());
        assertEquals(2, session.ghosts().size());
        assertTrue(session.maze().remainingPellets() > 0);
        assertTrue(session.maze().seed() != maze.seed());
    }
}
