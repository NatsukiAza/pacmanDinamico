package com.circostudio.pacman.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.circostudio.pacman.PacmanGame;

public final class MenuScreen extends ScreenAdapter {
    private final PacmanGame game;
    private final Stage stage;

    public MenuScreen(PacmanGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.batch);
        Table root = new Table();
        root.setFillParent(true);
        Label title = new Label("PAC-MAN DINAMICO", game.skin, "title");
        title.setFontScale(2.6f);
        Label subtitle = new Label("Procedural maze  ·  graph  ·  recursive carve  ·  BFS ghosts", game.skin, "muted");
        TextButton play = new TextButton("  PLAY  ", game.skin);
        TextButton quit = new TextButton("  QUIT  ", game.skin);
        play.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.showGame();
            }
        });
        quit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
        root.add(title).padBottom(18).row();
        root.add(subtitle).padBottom(40).row();
        root.add(play).width(220).height(48).padBottom(12).row();
        root.add(quit).width(220).height(48);
        stage.addActor(root);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.03f, 0.04f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
