package com.circostudio.pacman.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.circostudio.pacman.entity.Ghost;
import com.circostudio.pacman.graph.Graph;
import com.circostudio.pacman.graph.Node;
import com.circostudio.pacman.maze.Maze;
import com.circostudio.pacman.sim.GameSession;

/** F1 overlay: the explicit maze graph plus each ghost's current BFS path. */
public final class GraphOverlay {
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final Color edge = new Color(0.2f, 0.95f, 0.7f, 0.55f);
    private final Color node = new Color(0.95f, 0.95f, 1f, 0.8f);

    public void render(PerspectiveCamera camera, GameSession session) {
        Maze maze = session.maze();
        Graph graph = maze.ghostGraph();
        shapes.setProjectionMatrix(camera.combined);
        GdxGl.blend();
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(edge);
        for (Node from : graph.nodes()) {
            for (Node to : graph.neighbors(from)) {
                if (from.x > to.x || (from.x == to.x && from.y > to.y)) {
                    continue;
                }
                shapes.line(from.x, 0.35f, from.y, to.x, 0.35f, to.y);
            }
        }
        int gi = 0;
        for (Ghost ghost : session.ghosts()) {
            Color color = pathColor(gi++);
            shapes.setColor(color);
            java.util.List<Node> path = ghost.debugPath;
            for (int i = 1; i < path.size(); i++) {
                Node a = path.get(i - 1);
                Node b = path.get(i);
                shapes.line(a.x, 0.55f, a.y, b.x, 0.55f, b.y);
            }
        }
        shapes.end();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(node);
        for (Node n : graph.nodes()) {
            shapes.box(n.x - 0.06f, 0.32f, n.y - 0.06f, 0.12f, 0.06f, 0.12f);
        }
        shapes.end();
        GdxGl.unblend();
    }

    private static Color pathColor(int index) {
        return switch (index % 4) {
            case 0 -> Color.RED;
            case 1 -> Color.PINK;
            case 2 -> Color.CYAN;
            default -> Color.ORANGE;
        };
    }

    public void dispose() {
        shapes.dispose();
    }

    private static final class GdxGl {
        private GdxGl() {
        }

        static void blend() {
            com.badlogic.gdx.Gdx.gl.glEnable(GL20.GL_BLEND);
            com.badlogic.gdx.Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            com.badlogic.gdx.Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        }

        static void unblend() {
            com.badlogic.gdx.Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
            com.badlogic.gdx.Gdx.gl.glDisable(GL20.GL_BLEND);
        }
    }
}
