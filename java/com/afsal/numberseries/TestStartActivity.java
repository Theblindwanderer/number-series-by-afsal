package com.afsal.numberseries;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Test start screen: the count, the total time, today's ten question test, and one button.
 * If a test was left unfinished it asks, first thing, whether to carry on or start fresh.
 */
public class TestStartActivity extends BaseActivity {

    private boolean asked = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        build();
        applyScale();
    }

    private void build() {
        LinearLayout container = (LinearLayout) findViewById(R.id.container);
        container.removeAllViews();

        Panel.heading(this, container, getString(R.string.menu_test_series));
        Panel.body(this, container, getString(R.string.series_n, prefs.level()));

        final TestState saved = TestState.fromJson(prefs.testStateRaw());

        if (saved != null) {
            Panel.button(this, container, getString(R.string.resume_test,
                    Math.min(saved.index + 1, saved.count), saved.count), true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(TestStartActivity.this, TestActivity.class));
                }
            });
            Panel.button(this, container, getString(R.string.reset_saved), false, new View.OnClickListener() {
                @Override public void onClick(View v) { confirmReset(); }
            });
        }

        Panel.label(this, container, getString(R.string.start_questions));
        Panel.body(this, container, String.valueOf(prefs.count()));
        Panel.label(this, container, getString(R.string.start_total_time));
        if (prefs.timer()) {
            int total = (int) Math.round(prefs.count() * prefs.rate() * 6.0);
            Panel.body(this, container, Ui.spoken(this, total));
        } else {
            Panel.body(this, container, getString(R.string.test_no_timer));
        }
        Panel.body(this, container, getString(R.string.start_change_in_settings));

        if (dailyDoneToday()) {
            Panel.body(this, container, getString(R.string.daily_today_done));
        } else {
            Panel.button(this, container, getString(R.string.daily_today_row), true, new View.OnClickListener() {
                @Override public void onClick(View v) { startDaily(); }
            });
        }

        Panel.button(this, container, getString(R.string.start_test), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                TestState st = TestState.create(Bank.get(TestStartActivity.this),
                        prefs.level(), prefs.count(), prefs.rate(), prefs.timer(), prefs.testOrder());
                prefs.saveTestState(st);
                startActivity(new Intent(TestStartActivity.this, TestActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        if (saved != null && !asked) {
            asked = true;
            askContinue(saved);
        }
    }

    /** Asks the one question, with Continue on the focused button. */
    private void askContinue(final TestState saved) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.unfinished_title)
                .setMessage(getString(R.string.unfinished_test_msg,
                        Math.min(saved.index + 1, saved.count), saved.count))
                .setPositiveButton(R.string.continue_session, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        startActivity(new Intent(TestStartActivity.this, TestActivity.class));
                    }
                })
                .setNegativeButton(R.string.start_fresh, null)
                .show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_saved_test_title)
                .setMessage(R.string.reset_saved_test_msg)
                .setPositiveButton(R.string.reset_confirm, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs.clearTestState();
                        build();
                        android.widget.Toast.makeText(TestStartActivity.this, R.string.reset_saved_done,
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private boolean dailyDoneToday() {
        return today().equals(prefs.dailyDone());
    }

    private void startDaily() {
        TestState st = TestState.createFromIds(Bank.get(this),
                DailyTest.pick(Bank.get(this), History.load(this), System.currentTimeMillis(),
                        prefs.dailyCompleted()), 10);
        prefs.saveTestState(st);
        startActivity(new Intent(this, TestActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        build();
    }
}
