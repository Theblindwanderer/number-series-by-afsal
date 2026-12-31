package com.afsal.numberseries;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** One part of the how to use guide. */
public class HowToSectionActivity extends BaseActivity {

    public static final String EXTRA_SECTION = "section";

    private static final int[] TITLES = {
            R.string.howto_settings_title, R.string.howto_practice_title, R.string.howto_test_title
    };

    private static final int[] BODIES = {
            R.string.howto_settings_body, R.string.howto_practice_body, R.string.howto_test_body
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);
        int section = getIntent().getIntExtra(EXTRA_SECTION, 0);
        if (section < 0 || section >= TITLES.length) section = 0;

        Panel.heading(this, container, getString(TITLES[section]));
        Panel.body(this, container, getString(BODIES[section]));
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
