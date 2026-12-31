package com.afsal.numberseries;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/**
 * Practice start screen: the order, how many questions, then Start. If a practice set was
 * left unfinished it asks first whether to carry on or start fresh.
 */
public class PracticeStartActivity extends BaseActivity {

    private static final int[] COUNTS = {10, 20, 25, 30, 35, 40};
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

        Panel.heading(this, container, getString(R.string.menu_practice_mode));

        final PracticeState saved = PracticeState.fromJson(prefs.practiceStateRaw());
        if (saved != null) {
            Panel.button(this, container, getString(R.string.resume_practice_row,
                    Math.min(saved.index + 1, saved.size()), saved.size()), true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(PracticeStartActivity.this, PracticeActivity.class));
                }
            });
            Panel.button(this, container, getString(R.string.reset_saved), false, new View.OnClickListener() {
                @Override public void onClick(View v) { confirmReset(); }
            });
        }

        Panel.label(this, container, getString(R.string.start_order));
        Panel.choices(this, container, Orders.practiceLabels(this), new int[]{0, 1, 2, 3, 4, 5},
                prefs.practiceOrder(), new Panel.OnInt() {
                    @Override public void on(int value) { prefs.setPracticeOrder(value); }
                });

        Panel.label(this, container, getString(R.string.start_practice_questions));
        Panel.choices(this, container, new String[]{
                getString(R.string.count_10), getString(R.string.count_20), getString(R.string.count_25),
                getString(R.string.count_30), getString(R.string.count_35), getString(R.string.count_40)
        }, COUNTS, prefs.practiceCount(), new Panel.OnInt() {
            @Override public void on(int value) { prefs.setPracticeCount(value); }
        });

        Panel.button(this, container, getString(R.string.start_practice), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                prefs.clearPracticeState();
                startActivity(new Intent(PracticeStartActivity.this, PracticeActivity.class));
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

    private void askContinue(final PracticeState saved) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.unfinished_title)
                .setMessage(getString(R.string.unfinished_practice_msg,
                        Math.min(saved.index + 1, saved.size()), saved.size()))
                .setPositiveButton(R.string.continue_session, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        startActivity(new Intent(PracticeStartActivity.this, PracticeActivity.class));
                    }
                })
                .setNegativeButton(R.string.start_fresh, null)
                .show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_saved_practice_title)
                .setMessage(R.string.reset_saved_practice_msg)
                .setPositiveButton(R.string.reset_confirm, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        prefs.clearPracticeState();
                        build();
                        android.widget.Toast.makeText(PracticeStartActivity.this, R.string.reset_saved_done,
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        build();
    }
}
