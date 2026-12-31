package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** Test start screen: the count, the total time, and one button. Both come from Settings. */
public class TestStartActivity extends BaseActivity {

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
            Panel.button(this, container,
                    getString(R.string.resume_test, Math.min(saved.index + 1, saved.count), saved.count),
                    true, new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            startActivity(new Intent(TestStartActivity.this, TestActivity.class));
                        }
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        build();
    }
}
