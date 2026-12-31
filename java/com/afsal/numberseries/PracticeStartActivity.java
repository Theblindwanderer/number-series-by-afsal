package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** Practice start screen: how many questions and in what order, then Start practice. */
public class PracticeStartActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        Panel.heading(this, container, getString(R.string.menu_practice_mode));
        Panel.label(this, container, getString(R.string.start_practice_questions));
        Panel.body(this, container, String.valueOf(Bank.get(this).size()));
        Panel.label(this, container, getString(R.string.start_order));
        Panel.body(this, container, Orders.name(this, prefs.practiceOrder()));
        Panel.body(this, container, getString(R.string.start_change_in_settings));

        Panel.button(this, container, getString(R.string.start_practice), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(PracticeStartActivity.this, PracticeActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        applyScale();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
    }
}
