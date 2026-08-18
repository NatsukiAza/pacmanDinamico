package com.circostudio.pacman;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.circostudio.pacman.audio.Sfx;
import com.circostudio.pacman.screens.GameOverScreen;
import com.circostudio.pacman.screens.GameScreen;
import com.circostudio.pacman.screens.MenuScreen;
import com.circostudio.pacman.ui.UiSkin;

public class PacmanGame extends Game {
    public SpriteBatch batch;
    public Skin skin;
    public Sfx sfx;

    @Override
    public void create() {
        batch = new SpriteBatch();
        skin = UiSkin.create();
        sfx = new Sfx();
        sfx.init();
        showMenu();
    }

    public void showMenu() {
        switchScreen(new MenuScreen(this));
    }

    public void showGame() {
        switchScreen(new GameScreen(this));
    }

    public void showGameOver(int score, int round) {
        switchScreen(new GameOverScreen(this, score, round));
    }

    private void switchScreen(com.badlogic.gdx.Screen next) {
        com.badlogic.gdx.Screen previous = getScreen();
        setScreen(next);
        if (previous != null) {
            previous.dispose();
        }
    }

    @Override
    public void dispose() {
        if (screen != null) {
            screen.dispose();
        }
        batch.dispose();
        skin.dispose();
        sfx.dispose();
    }

    public static int width() {
        return Gdx.graphics.getWidth();
    }

    public static int height() {
        return Gdx.graphics.getHeight();
    }
}
