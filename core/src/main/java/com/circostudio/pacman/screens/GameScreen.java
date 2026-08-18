package com.circostudio.pacman.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.circostudio.pacman.GameConfig;
import com.circostudio.pacman.PacmanGame;
import com.circostudio.pacman.entity.Direction;
import com.circostudio.pacman.render.GraphOverlay;
import com.circostudio.pacman.render.MazeRenderer;
import com.circostudio.pacman.sim.GameSession;
import com.circostudio.pacman.sim.SfxEvent;
import com.circostudio.pacman.ui.Hud;

public final class GameScreen extends ScreenAdapter {
    private final PacmanGame game;
    private final GameSession session;
    private final MazeRenderer renderer;
    private final GraphOverlay overlay;
    private final Stage stage;
    private final Hud hud;
    private final Label hint;

    public GameScreen(PacmanGame game) {
        this.game = game;
        this.session = new GameSession();
        this.renderer = new MazeRenderer();
        this.overlay = new GraphOverlay();
        this.stage = new Stage(new ScreenViewport(), game.batch);
        this.hud = new Hud(stage, game.skin);
        this.hint = new Label("WASD / arrows   ESC pause   F1 graph", game.skin, "muted");
        hint.setPosition(16, 16);
        stage.addActor(hint);
        renderer.bind(session.maze());
    }

    @Override
    public void show() {
        InputMultiplexer multiplexer = new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE) {
                    session.togglePause();
                    return true;
                }
                if (keycode == Input.Keys.F1) {
                    session.toggleDebug();
                    return true;
                }
                Direction dir = keyDirection(keycode);
                if (dir != Direction.NONE) {
                    session.bufferInput(dir);
                    return true;
                }
                return false;
            }
        });
        Gdx.input.setInputProcessor(multiplexer);
    }

    @Override
    public void render(float delta) {
        pollHeldKeys();
        float dt = Math.min(Math.max(delta, 0f), GameConfig.MAX_FRAME_SECONDS);
        session.update(dt);
        for (SfxEvent event : session.drainSfx()) {
            game.sfx.play(event);
        }
        renderer.render(session, dt);
        if (session.debugOverlay()) {
            overlay.render(renderer.camera(), session);
        }
        Gdx.gl.glDisable(com.badlogic.gdx.graphics.GL20.GL_DEPTH_TEST);
        hud.refresh(session);
        stage.act(dt);
        stage.draw();
        if (session.gameOver()) {
            game.showGameOver(session.score(), session.round());
        }
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        renderer.dispose();
        overlay.dispose();
        stage.dispose();
    }

    private void pollHeldKeys() {
        Direction held = Direction.NONE;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            held = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            held = Direction.RIGHT;
        } else if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            held = Direction.UP;
        } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            held = Direction.DOWN;
        }
        if (held != Direction.NONE) {
            session.bufferInput(held);
        }
    }

    private static Direction keyDirection(int keycode) {
        return switch (keycode) {
            case Input.Keys.LEFT, Input.Keys.A -> Direction.LEFT;
            case Input.Keys.RIGHT, Input.Keys.D -> Direction.RIGHT;
            case Input.Keys.UP, Input.Keys.W -> Direction.UP;
            case Input.Keys.DOWN, Input.Keys.S -> Direction.DOWN;
            default -> Direction.NONE;
        };
    }
}
