package com.circostudio.pacman.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.circostudio.pacman.sim.SfxEvent;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Tiny generated WAV beeps so the eat-feedback exists without an art pipeline. */
public final class Sfx {
    private Sound eatDot;
    private Sound eatPower;
    private Sound eatGhost;
    private Sound death;
    private Sound round;

    public void init() {
        eatDot = Gdx.audio.newSound(writeWav("eat-dot", 880, 0.05f, 0.35f));
        eatPower = Gdx.audio.newSound(writeWav("eat-power", 320, 0.16f, 0.4f));
        eatGhost = Gdx.audio.newSound(writeWav("eat-ghost", 1240, 0.1f, 0.4f));
        death = Gdx.audio.newSound(writeWav("death", 180, 0.35f, 0.5f));
        round = Gdx.audio.newSound(writeWav("round", 520, 0.12f, 0.35f));
    }

    public void play(SfxEvent event) {
        switch (event) {
            case EAT_DOT -> eatDot.play();
            case EAT_POWER -> eatPower.play();
            case EAT_GHOST -> eatGhost.play();
            case DEATH -> death.play();
            case ROUND -> round.play();
        }
    }

    public void dispose() {
        if (eatDot != null) {
            eatDot.dispose();
        }
        if (eatPower != null) {
            eatPower.dispose();
        }
        if (eatGhost != null) {
            eatGhost.dispose();
        }
        if (death != null) {
            death.dispose();
        }
        if (round != null) {
            round.dispose();
        }
    }

    private static FileHandle writeWav(String name, float hz, float seconds, float volume) {
        FileHandle file = Gdx.files.local(name + ".wav");
        file.writeBytes(pcmWav(hz, seconds, volume), false);
        return file;
    }

    private static byte[] pcmWav(float hz, float seconds, float volume) {
        int sampleRate = 22050;
        int samples = Math.max(1, (int) (sampleRate * seconds));
        try {
            ByteArrayOutputStream raw = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(raw);
            out.writeBytes("RIFF");
            out.writeInt(Integer.reverseBytes(36 + samples * 2));
            out.writeBytes("WAVE");
            out.writeBytes("fmt ");
            out.writeInt(Integer.reverseBytes(16));
            out.writeShort(Short.reverseBytes((short) 1));
            out.writeShort(Short.reverseBytes((short) 1));
            out.writeInt(Integer.reverseBytes(sampleRate));
            out.writeInt(Integer.reverseBytes(sampleRate * 2));
            out.writeShort(Short.reverseBytes((short) 2));
            out.writeShort(Short.reverseBytes((short) 16));
            out.writeBytes("data");
            out.writeInt(Integer.reverseBytes(samples * 2));
            for (int i = 0; i < samples; i++) {
                float t = i / (float) sampleRate;
                float envelope = 1f - (i / (float) samples);
                double sample = Math.sin(2 * Math.PI * hz * t) * volume * envelope;
                out.writeShort(Short.reverseBytes((short) (sample * 32767)));
            }
            out.flush();
            return raw.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Could not build wav", e);
        }
    }
}
