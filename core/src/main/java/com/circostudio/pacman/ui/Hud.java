package com.circostudio.pacman.ui;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.circostudio.pacman.sim.GameSession;

public final class Hud {
    private final Label score;
    private final Label lives;
    private final Label round;
    private final Label status;

    public Hud(Stage stage, Skin skin) {
        score = new Label("", skin, "hud");
        lives = new Label("", skin, "hud");
        round = new Label("", skin, "hud");
        status = new Label("", skin, "title");
        status.setAlignment(Align.center);

        Table top = new Table();
        top.setFillParent(true);
        top.top().pad(16);
        top.add(score).expandX().left();
        top.add(round).expandX().center();
        top.add(lives).expandX().right();
        stage.addActor(top);

        Table banner = new Table();
        banner.setFillParent(true);
        banner.top().padTop(48);
        banner.add(status);
        stage.addActor(banner);
    }

    public void refresh(GameSession session) {
        score.setText("SCORE  " + session.score());
        lives.setText("LIVES  " + Math.max(0, session.lives()));
        round.setText("ROUND  " + session.round());
        if (session.paused()) {
            status.setText("PAUSED\nESC to resume");
        } else if (session.phase() == GameSession.Phase.INTRO) {
            status.setText("ROUND " + session.round());
        } else if (session.phase() == GameSession.Phase.DYING) {
            status.setText("!");
        } else {
            status.setText("");
        }
    }
}
