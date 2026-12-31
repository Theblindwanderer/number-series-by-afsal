package com.afsal.numberseries;

import android.content.Context;
import android.content.SharedPreferences;

/** All saved settings and progress. */
public class Prefs {
    public static final String NAME = "number_series_prefs";

    public static final String K_LANG = "lang";
    public static final String K_COUNT = "test_count";
    public static final String K_RATE = "test_rate";        // tenths of a minute per question
    public static final String K_TIMER = "test_timer";
    public static final String K_SOUNDS = "sounds";
    public static final String K_SHUFFLE = "shuffle";
    public static final String K_TEXTSIZE = "text_size";
    public static final String K_VIBRATE = "vibrate";
    public static final String K_CORRECT_SOUND = "correct_sound";
    public static final String K_WRONG_SOUND = "wrong_sound";
    public static final String K_TIMER_SOUND = "timer_sound";
    public static final String K_LEVEL = "level";
    public static final String K_STATE = "test_state";
    public static final String K_PRACTICE_SEED = "practice_seed";
    public static final String K_PRACTICE_INDEX = "practice_index";
    public static final String K_PRACTICE_COUNT = "practice_count";
    public static final String K_PRACTICE_STATE = "practice_state";
    public static final String K_SETUP_DONE = "setup_done";
    public static final String K_DAILY_DONE = "daily_done";
    public static final String K_DAILY_COMPLETED = "daily_completed";
    public static final String K_PRACTICE_ORDER = "practice_order";
    public static final String K_TEST_ORDER = "test_order";

    private final SharedPreferences sp;

    public Prefs(Context c) {
        sp = c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public String lang() { return sp.getString(K_LANG, "en"); }
    public void setLang(String v) { sp.edit().putString(K_LANG, v).commit(); }

    public int count() { return sp.getInt(K_COUNT, 20); }
    public void setCount(int v) { sp.edit().putInt(K_COUNT, v).apply(); }

    public int rate() { return sp.getInt(K_RATE, 10); }
    public void setRate(int v) { sp.edit().putInt(K_RATE, v).apply(); }

    public boolean timer() { return sp.getBoolean(K_TIMER, true); }
    public void setTimer(boolean v) { sp.edit().putBoolean(K_TIMER, v).apply(); }

    /** One switch for sound and vibration together. */
    public boolean feedbackOn() { return sp.getBoolean(K_SOUNDS, true); }
    public void setFeedbackOn(boolean v) { sp.edit().putBoolean(K_SOUNDS, v).apply(); }

    public int correctSound() { return sp.getInt(K_CORRECT_SOUND, 1); }
    public void setCorrectSound(int v) { sp.edit().putInt(K_CORRECT_SOUND, v).apply(); }

    public int wrongSound() { return sp.getInt(K_WRONG_SOUND, 1); }
    public void setWrongSound(int v) { sp.edit().putInt(K_WRONG_SOUND, v).apply(); }

    // 1 is Beep in Sounds.TIMER_RES: the timer must sound different from a correct answer
    public int timerSound() { return sp.getInt(K_TIMER_SOUND, 1); }
    public void setTimerSound(int v) { sp.edit().putInt(K_TIMER_SOUND, v).apply(); }

    public boolean shuffle() { return sp.getBoolean(K_SHUFFLE, true); }
    public void setShuffle(boolean v) { sp.edit().putBoolean(K_SHUFFLE, v).apply(); }

    public int textSize() { return sp.getInt(K_TEXTSIZE, 0); }
    public void setTextSize(int v) { sp.edit().putInt(K_TEXTSIZE, v).apply(); }

    public float textScale() {
        int t = textSize();
        if (t == 1) return 1.25f;
        if (t == 2) return 1.5f;
        return 1.0f;
    }

    public boolean vibrate() { return sp.getBoolean(K_VIBRATE, true); }
    public void setVibrate(boolean v) { sp.edit().putBoolean(K_VIBRATE, v).apply(); }

    public int level() { return sp.getInt(K_LEVEL, 1); }
    public void setLevel(int v) { sp.edit().putInt(K_LEVEL, v).apply(); }

    public long practiceSeed() {
        long s = sp.getLong(K_PRACTICE_SEED, 0L);
        if (s == 0L) {
            s = System.currentTimeMillis();
            sp.edit().putLong(K_PRACTICE_SEED, s).apply();
        }
        return s;
    }
    public void newPracticeSeed() {
        sp.edit().putLong(K_PRACTICE_SEED, System.currentTimeMillis()).apply();
        sp.edit().putInt(K_PRACTICE_INDEX, 0).apply();
    }

    public int practiceOrder() { return sp.getInt(K_PRACTICE_ORDER, 0); }
    public void setPracticeOrder(int v) { sp.edit().putInt(K_PRACTICE_ORDER, v).apply(); }

    public int testOrder() { return sp.getInt(K_TEST_ORDER, 0); }
    public void setTestOrder(int v) { sp.edit().putInt(K_TEST_ORDER, v).apply(); }

    public int practiceCount() { return sp.getInt(K_PRACTICE_COUNT, 20); }
    public void setPracticeCount(int v) { sp.edit().putInt(K_PRACTICE_COUNT, v).apply(); }

    public int practiceIndex() { return sp.getInt(K_PRACTICE_INDEX, 0); }
    public void setPracticeIndex(int v) { sp.edit().putInt(K_PRACTICE_INDEX, v).apply(); }

    public String practiceStateRaw() { return sp.getString(K_PRACTICE_STATE, null); }
    public void savePracticeState(PracticeState st) {
        if (st == null) return;
        sp.edit().putString(K_PRACTICE_STATE, st.toJson()).commit();
    }
    public void clearPracticeState() { sp.edit().remove(K_PRACTICE_STATE).commit(); }

    public boolean setupDone() { return sp.getBoolean(K_SETUP_DONE, false); }
    public void setSetupDone(boolean v) { sp.edit().putBoolean(K_SETUP_DONE, v).commit(); }

    public String dailyDone() { return sp.getString(K_DAILY_DONE, ""); }
    public void setDailyDone(String day) { sp.edit().putString(K_DAILY_DONE, day).commit(); }

    /** How many daily tests he has finished, counted one by one and not by calendar days. */
    public int dailyCompleted() { return sp.getInt(K_DAILY_COMPLETED, 0); }
    public void bumpDailyCompleted() {
        sp.edit().putInt(K_DAILY_COMPLETED, dailyCompleted() + 1).commit();
    }

    public String testStateRaw() { return sp.getString(K_STATE, null); }
    public void saveTestState(TestState st) {
        if (st == null) return;
        sp.edit().putString(K_STATE, st.toJson()).commit();
    }
    public void clearTestState() { sp.edit().remove(K_STATE).commit(); }
}
