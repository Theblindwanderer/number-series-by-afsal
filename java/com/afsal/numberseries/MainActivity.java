package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends BaseActivity {

    private static final int[] MENU_IDS = {R.id.btnTestSeries, R.id.btnPracticeMode};

    private boolean ready = false;

    private void setMenuEnabled(boolean on) {
        for (int i = 0; i < MENU_IDS.length; i++) {
            View v = findViewById(MENU_IDS[i]);
            if (v != null) v.setEnabled(on);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        applyScale();
        setMenuEnabled(false);

        Bank.load(this, new Runnable() {
            @Override public void run() {
                TextView loading = (TextView) findViewById(R.id.loading);
                ready = Bank.isLoaded();
                if (ready) {
                    if (loading != null) loading.setVisibility(View.GONE);
                    setMenuEnabled(true);
                    showResume();
                    firstRun();
                } else if (loading != null) {
                    loading.setText(R.string.load_failed);
                    loading.setContentDescription(getString(R.string.load_failed));
                }
            }
        });

        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.btnTestSeries).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TestStartActivity.class));
            }
        });
        findViewById(R.id.btnPracticeMode).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, PracticeStartActivity.class));
            }
        });
    }

    /** The Resume row appears only when a session was left unfinished, and names its mode. */
    private void showResume() {
        LinearLayout box = (LinearLayout) findViewById(R.id.resumeBox);
        if (box == null) return;
        box.removeAllViews();

        TestState test = TestState.fromJson(prefs.testStateRaw());
        final PracticeState practice = PracticeState.fromJson(prefs.practiceStateRaw());

        if (test != null) {
            Panel.button(this, box, getString(R.string.resume_test,
                    Math.min(test.index + 1, test.count), test.count), true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, TestActivity.class));
                }
            });
        } else if (practice != null) {
            Panel.button(this, box, getString(R.string.resume_practice_row,
                    Math.min(practice.index + 1, practice.size()), practice.size()), true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, PracticeActivity.class));
                }
            });
        }
    }

    /** The one time setup screen, after the questions are loaded, and only once. */
    private void firstRun() {
        if (prefs.setupDone()) return;
        prefs.setSetupDone(true);
        startActivity(new Intent(this, SetupActivity.class));
    }

    private void openDaily() {
        if (!Bank.isLoaded()) return;
        TestState st = TestState.createFromIds(Bank.get(this),
                DailyTest.pick(Bank.get(this), History.load(this), System.currentTimeMillis(),
                        prefs.dailyCompleted()), 10);
        prefs.saveTestState(st);
        startActivity(new Intent(this, TestActivity.class));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra("daily", false)) openDaily();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        if (ready) showResume();
        // re-arm the daily alarm on every open: a reboot clears it, and this puts it back
        if (Reminder.on(this)) Reminder.schedule(this);
        if (getIntent() != null && getIntent().getBooleanExtra("daily", false)) {
            getIntent().removeExtra("daily");
            openDaily();
        }
    }
}
