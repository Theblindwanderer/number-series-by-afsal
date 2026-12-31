package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/**
 * The end of a practice set: how many questions were attempted and how long the set took.
 * Deliberately no right and wrong totals: in practice every question is cleared before he
 * moves on, so those numbers would say nothing.
 */
public class PracticeSummaryActivity extends BaseActivity {

    public static final String E_ATTEMPTED = "attempted";
    public static final String E_TOTAL = "total";
    public static final String E_SECONDS = "seconds";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        int attempted = getIntent().getIntExtra(E_ATTEMPTED, 0);
        int total = getIntent().getIntExtra(E_TOTAL, 0);
        int seconds = getIntent().getIntExtra(E_SECONDS, 0);

        Panel.heading(this, container, getString(R.string.practice_summary_title));
        Panel.body(this, container, getString(R.string.summary_attempted, attempted, total));
        Panel.body(this, container, getString(R.string.summary_time, Ui.spoken(this, seconds)));
        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent it = new Intent(PracticeSummaryActivity.this, MainActivity.class);
                it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(it);
                finish();
            }
        });
        applyScale();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
