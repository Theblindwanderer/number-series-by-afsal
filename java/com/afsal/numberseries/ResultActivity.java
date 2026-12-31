package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONArray;

public class ResultActivity extends BaseActivity {

    public static final String E_LEVEL = "level";
    public static final String E_TOTAL = "total";
    public static final String E_CORRECT = "correct";
    public static final String E_WRONG = "wrong";
    public static final String E_UNANSWERED = "unanswered";
    public static final String E_ELAPSED = "elapsed";
    public static final String E_WRONG_IDS = "wrongIds";
    public static final String E_IDS = "ids";
    public static final String E_CHOSEN = "chosen";
    public static final String E_SUBMITTED = "submitted";
    public static final String E_SECONDS = "seconds";

    private int level = 1;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_result);

        level = getIntent().getIntExtra(E_LEVEL, 1);
        int total = getIntent().getIntExtra(E_TOTAL, 0);
        int correct = getIntent().getIntExtra(E_CORRECT, 0);
        int wrong = getIntent().getIntExtra(E_WRONG, 0);
        int unanswered = getIntent().getIntExtra(E_UNANSWERED, 0);
        int elapsed = getIntent().getIntExtra(E_ELAPSED, 0);
        String wrongIds = getIntent().getStringExtra(E_WRONG_IDS);
        if (wrongIds == null) wrongIds = "[]";

        int pct = total > 0 ? Math.round(correct * 100f / total) : 0;

        TextView heading = (TextView) findViewById(R.id.heading);
        TextView lineAttempted = (TextView) findViewById(R.id.lineAttempted);
        TextView lineCorrect = (TextView) findViewById(R.id.lineCorrect);
        TextView lineWrong = (TextView) findViewById(R.id.lineWrong);
        TextView lineUnanswered = (TextView) findViewById(R.id.lineUnanswered);
        TextView lineScore = (TextView) findViewById(R.id.lineScore);
        TextView lineTime = (TextView) findViewById(R.id.lineTime);
        Button btnWrong = (Button) findViewById(R.id.btnWrong);

        String timeText = Ui.spoken(this, elapsed);
        heading.setText(getString(R.string.result_heading, level));
        int attempted = correct + wrong;
        lineAttempted.setText(getString(R.string.result_attempted, attempted, total));
        lineCorrect.setText(getString(R.string.result_correct, correct));
        lineWrong.setText(getString(R.string.result_wrong, wrong));
        lineUnanswered.setText(getString(R.string.result_unanswered, unanswered));
        lineScore.setText(getString(R.string.result_score, correct, total, pct));
        lineTime.setText(getString(R.string.result_time, timeText));

        String summary = heading.getText().toString() + ". " + lineAttempted.getText().toString() + ". "
                + lineCorrect.getText().toString() + ". "
                + lineWrong.getText().toString() + ". "
                + lineUnanswered.getText().toString() + ". "
                + lineScore.getText().toString() + ". " + lineTime.getText().toString() + ".";
        heading.setContentDescription(summary);

        int wrongCount = countIds(wrongIds);
        if (wrongCount == 0) {
            btnWrong.setEnabled(false);
            btnWrong.setText(R.string.result_none_wrong);
            btnWrong.setContentDescription(getString(R.string.result_none_wrong));
        } else {
            btnWrong.setText(getString(R.string.practice_wrong_questions, wrongCount));
            btnWrong.setContentDescription(getString(R.string.practice_wrong_questions, wrongCount));
            btnWrong.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent it = new Intent(ResultActivity.this, PracticeActivity.class);
                    it.putExtra(PracticeActivity.EXTRA_IDS, getIntent().getStringExtra(E_WRONG_IDS));
                    startActivity(it);
                }
            });
        }

        findViewById(R.id.btnNextLevel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startLevel(level + 1); }
        });
        findViewById(R.id.btnRepeat).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startLevel(level); }
        });
        findViewById(R.id.btnMenu).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent it = new Intent(ResultActivity.this, MainActivity.class);
                it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(it);
                finish();
            }
        });

        buildReport();

        applyScale();
    }

    private void buildReport() {
        android.widget.LinearLayout box = (android.widget.LinearLayout) findViewById(R.id.reportBox);
        String[] ids = getIntent().getStringArrayExtra(E_IDS);
        int[] chosen = getIntent().getIntArrayExtra(E_CHOSEN);
        boolean[] submitted = getIntent().getBooleanArrayExtra(E_SUBMITTED);
        int[] seconds = getIntent().getIntArrayExtra(E_SECONDS);
        if (box == null) return;
        java.util.List<String> lines = Report.build(this, Bank.get(this), ids, chosen, seconds, submitted);
        for (int i = 0; i < lines.size(); i++) {
            android.widget.TextView tv = new android.widget.TextView(this);
            tv.setText(lines.get(i));
            tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 18);
            tv.setTextColor(getResources().getColor(R.color.text));
            tv.setLineSpacing(Ui.dp(this, 3), 1f);
            tv.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            box.addView(tv);
        }
    }

    private int countIds(String json) {
        try {
            JSONArray a = new JSONArray(json);
            return a.length();
        } catch (Exception e) {
            return 0;
        }
    }

    private void startLevel(int lvl) {
        prefs.setLevel(lvl);
        TestState st = TestState.create(Bank.get(this), lvl, prefs.count(), prefs.rate(), prefs.timer(), prefs.testOrder());
        prefs.saveTestState(st);
        startActivity(new Intent(this, TestActivity.class));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
