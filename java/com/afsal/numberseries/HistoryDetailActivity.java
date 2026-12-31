package com.afsal.numberseries;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import java.util.List;

/** One saved test: its numbers, and how each pattern type went in it. */
public class HistoryDetailActivity extends BaseActivity {

    public static final String EXTRA_INDEX = "index";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        List<History.Record> all = History.load(this);
        int index = getIntent().getIntExtra(EXTRA_INDEX, 0);
        if (index < 0 || index >= all.size()) {
            finish();
            return;
        }
        History.Record r = all.get(index);

        Panel.heading(this, container, getString(R.string.detail_title, index + 1));
        Panel.body(this, container, getString(R.string.result_attempted, r.correct + r.wrong, r.count));
        Panel.body(this, container, getString(R.string.result_correct, r.correct));
        Panel.body(this, container, getString(R.string.result_wrong, r.wrong));
        Panel.body(this, container, getString(R.string.result_unanswered, r.unattempted));
        Panel.body(this, container, getString(R.string.result_time, Ui.spoken(this, r.seconds)));

        if (!r.types.isEmpty()) {
            Panel.label(this, container, getString(R.string.report_title));
            for (int i = 0; i < r.types.size(); i++) {
                History.TypeStat ts = r.types.get(i);
                Panel.body(this, container, getString(R.string.type_row,
                        Report.typeName(this, ts.type), ts.correct, ts.attempted,
                        Ui.spoken(this, ts.seconds)));
            }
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
