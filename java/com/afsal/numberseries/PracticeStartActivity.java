package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/**
 * Practice start screen: the order, how many questions, then Start. Both choices are saved
 * here and are the same ones Practice settings shows, so the two never disagree.
 */
public class PracticeStartActivity extends BaseActivity {

    private static final int[] COUNTS = {10, 20, 25, 30, 35, 40};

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
                startActivity(new Intent(PracticeStartActivity.this, PracticeActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        build();
    }
}
