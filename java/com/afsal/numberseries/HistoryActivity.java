package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import java.text.DateFormat;
import android.view.View;
import android.widget.LinearLayout;

import java.util.Date;
import java.util.List;

/**
 * Test history: what the last tests came to, the best and the average, whether the
 * numbers are improving, and the saved tests themselves. Everything is computed here on
 * the phone from records kept on the phone.
 */
public class HistoryActivity extends BaseActivity {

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
        Panel.heading(this, container, getString(R.string.history_title));

        List<History.Record> all = History.load(this);
        if (all.isEmpty()) {
            Panel.body(this, container, getString(R.string.history_empty));
        } else {
            Panel.heading(this, container, getString(R.string.progress_title));
            Panel.label(this, container, getString(R.string.progress_last_five));
            int n = Math.min(5, all.size());
            for (int i = 0; i < n; i++) {
                Panel.body(this, container, row(all.get(i)));
            }
            History.Record best = History.best(all);
            if (best != null) {
                Panel.body(this, container, getString(R.string.progress_best,
                        best.correct, best.count, best.percent(), when(best.when)));
            }
            int avg = History.average(all, Math.min(5, all.size()));
            if (avg >= 0) {
                Panel.body(this, container, getString(R.string.progress_average, avg));
            }
            Panel.body(this, container, improving(all));

            for (int i = 0; i < all.size(); i++) {
                final int idx = i;
                Panel.button(this, container, row(all.get(i)), true, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent it = new Intent(HistoryActivity.this, HistoryDetailActivity.class);
                        it.putExtra(HistoryDetailActivity.EXTRA_INDEX, idx);
                        startActivity(it);
                    }
                });
            }
        }

        Panel.button(this, container, getString(R.string.back_to_settings), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
    }

    private String row(History.Record r) {
        return getString(R.string.history_row, when(r.when), r.count, r.correct, r.wrong,
                r.unattempted, Ui.spoken(this, r.seconds));
    }

    private String when(long ms) {
        return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(ms));
    }

    /** Says plainly whether the last three tests are better than the three before them. */
    private String improving(List<History.Record> all) {
        int verdict = History.verdict(all);
        if (verdict == History.NEED_MORE) return getString(R.string.progress_need_more);
        int last = History.averageOf(all, 0, 3);
        int before = History.averageOf(all, 3, 3);
        if (verdict == History.IMPROVING) return getString(R.string.progress_improving, last, before);
        if (verdict == History.SLIPPING) return getString(R.string.progress_slipping, last, before);
        return getString(R.string.progress_steady, last);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        build();
    }
}
