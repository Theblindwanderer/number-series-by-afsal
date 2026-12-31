package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** How to use: three parts, one screen each. */
public class HowToActivity extends BaseActivity {

    private static final int[] TITLES = {
            R.string.howto_settings_title, R.string.howto_practice_title, R.string.howto_test_title
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        Panel.heading(this, container, getString(R.string.sec_how_to_use));
        for (int i = 0; i < TITLES.length; i++) {
            final int section = i;
            Panel.button(this, container, getString(TITLES[i]), true, new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent it = new Intent(HowToActivity.this, HowToSectionActivity.class);
                    it.putExtra(HowToSectionActivity.EXTRA_SECTION, section);
                    startActivity(it);
                }
            });
        }
        Panel.button(this, container, getString(R.string.back_to_settings), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        applyScale();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
