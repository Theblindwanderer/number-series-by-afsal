package com.afsal.numberseries;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Short reward sounds (synthesised, half a second to a second each), plus vibration.
 * One setting turns both on and off.
 */
public class Sounds {

    private static final int[] CORRECT_RES = {
            0,
            R.raw.correct_1_chime,
            R.raw.correct_2_applause,
            R.raw.correct_3_sparkle,
            R.raw.correct_4_bell,
            R.raw.correct_5_fanfare
    };

    private static final int[] WRONG_RES = {
            0,
            R.raw.wrong_1_buzz,
            R.raw.wrong_2_thud,
            R.raw.wrong_3_descend,
            R.raw.wrong_4_click,
            R.raw.wrong_5_womp
    };

    private static final int[] TIMER_RES = {
            0,
            R.raw.timer_1_beep,
            R.raw.timer_2_tick,
            R.raw.timer_3_chime
    };

    private static final long[] VIBRATE_CORRECT = {0, 60, 90, 60, 90, 60};
    private static final long[] VIBRATE_WRONG = {0, 1500};

    private final Context ctx;
    private final SoundPool pool;
    private final boolean enabled;
    private final int[] correctIds = new int[CORRECT_RES.length];
    private final int[] wrongIds = new int[WRONG_RES.length];
    private final int[] timerIds = new int[TIMER_RES.length];
    private final int correctChoice;
    private final int wrongChoice;
    private final int timerChoice;

    public Sounds(Context c) {
        ctx = c;
        Prefs p = new Prefs(c);
        enabled = p.feedbackOn();
        correctChoice = clamp(p.correctSound(), CORRECT_RES.length - 1);
        wrongChoice = clamp(p.wrongSound(), WRONG_RES.length - 1);
        timerChoice = clamp(p.timerSound(), TIMER_RES.length - 1);

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        SoundPool sp;
        try {
            sp = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build();
        } catch (Exception e) {
            sp = null;
        }
        pool = sp;
        if (pool != null) {
            for (int i = 1; i < CORRECT_RES.length; i++) correctIds[i] = pool.load(c, CORRECT_RES[i], 1);
            for (int i = 1; i < WRONG_RES.length; i++) wrongIds[i] = pool.load(c, WRONG_RES[i], 1);
            for (int i = 1; i < TIMER_RES.length; i++) timerIds[i] = pool.load(c, TIMER_RES[i], 1);
        }
    }

    private static int clamp(int v, int max) {
        if (v < 0) return 0;
        if (v > max) return max;
        return v;
    }

    /** Plays one of the picker sounds by its position, for the settings preview. */
    public void previewCorrect(int choice) {
        play(correctIds, choice);
    }

    public void previewWrong(int choice) {
        play(wrongIds, choice);
    }

    public void previewTimer(int choice) {
        play(timerIds, choice);
    }

    private void play(int[] ids, int choice) {
        if (pool == null || choice <= 0 || choice >= ids.length) return;
        try {
            pool.play(ids[choice], 1f, 1f, 1, 0, 1f);
        } catch (Exception ignored) { }
    }

    public void correct() {
        if (!enabled) return;
        play(correctIds, correctChoice);
        vibrate(VIBRATE_CORRECT);
    }

    public void wrong() {
        if (!enabled) return;
        play(wrongIds, wrongChoice);
        vibrate(VIBRATE_WRONG);
    }

    /** One beep of the chosen timer sound. */
    public void timerBeep() {
        if (!enabled) return;
        play(timerIds, timerChoice);
    }

    public boolean timerSoundOn() {
        return enabled && timerChoice != 0;
    }

    private void vibrate(long[] pattern) {
        try {
            Vibrator v = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            v.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } catch (SecurityException ignored) {
        } catch (Exception ignored) { }
    }

    public void release() {
        if (pool != null) {
            try { pool.release(); } catch (Exception ignored) { }
        }
    }
}
