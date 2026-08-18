package com.circostudio.pacman.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

public final class UiSkin {
    private UiSkin() {
    }

    public static Skin create() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font, BitmapFont.class);

        Pixmap pixmap = new Pixmap(8, 8, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture white = new Texture(pixmap);
        pixmap.dispose();
        skin.add("white", white);

        Label.LabelStyle body = new Label.LabelStyle(font, Color.WHITE);
        skin.add("default", body);
        Label.LabelStyle title = new Label.LabelStyle(font, new Color(1f, 0.92f, 0.2f, 1f));
        skin.add("title", title);
        Label.LabelStyle hud = new Label.LabelStyle(font, new Color(0.85f, 0.9f, 1f, 1f));
        skin.add("hud", hud);
        Label.LabelStyle muted = new Label.LabelStyle(font, new Color(0.7f, 0.75f, 0.9f, 1f));
        skin.add("muted", muted);

        TextButton.TextButtonStyle button = new TextButton.TextButtonStyle();
        button.font = font;
        button.up = skin.newDrawable("white", new Color(0.12f, 0.16f, 0.42f, 1f));
        button.over = skin.newDrawable("white", new Color(0.2f, 0.28f, 0.62f, 1f));
        button.down = skin.newDrawable("white", new Color(0.9f, 0.8f, 0.15f, 1f));
        button.fontColor = Color.WHITE;
        button.downFontColor = Color.BLACK;
        skin.add("default", button);
        return skin;
    }
}
