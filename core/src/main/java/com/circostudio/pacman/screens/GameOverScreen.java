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

public final class GameOverScreen extends ScreenAdapter {
    private final PacmanGame game;
    private final Stage stage;

    public GameOverScreen(PacmanGame game, int score, int round) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.batch);
        Table root = new Table();
        root.setFillParent(true);
        Label title = new Label("GAME OVER", game.skin, "title");
        title.setFontScale(2.2f);
        Label stats = new Label("Score  " + score + "\nRound  " + round, game.skin, "hud");
        TextButton again = new TextButton("  PLAY AGAIN  ", game.skin);
        TextButton menu = new TextButton("  MENU  ", game.skin);
        again.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.showGame();
            }
        });
        menu.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.showMenu();
            }
        });
        root.add(title).padBottom(18).row();
        root.add(stats).padBottom(36).row();
        root.add(again).width(240).height(48).padBottom(12).row();
        root.add(menu).width(240).height(48);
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
