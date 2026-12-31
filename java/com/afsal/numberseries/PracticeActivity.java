package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Practice: a set of questions, no timer, an elapsed clock counting up, try again until
 * correct, a hint and the working on demand. When the set ends, a summary says how many
 * questions were attempted and how long it took.
 */
public class PracticeActivity extends BaseActivity {

    public static final String EXTRA_IDS = "ids";

    private final List<Q> list = new ArrayList<Q>();
    private boolean[] solved;
    private boolean[] revealed;
    private boolean[] attempted;
    private boolean[][] wrongPick;
    private int index = 0;
    private boolean wrongSet = false;
    private Sounds sounds;

    private TextView qCounter, question, explanation, feedback, tvTime;
    private final Button[] opts = new Button[4];
    private Button btnExplain, btnHint, btnNext;
    private TextView hintText;
    private int hintIndex = -1;

    private final Handler h = new Handler(Looper.getMainLooper());
    private long startedAt = 0;
    private int accumulated = 0;
    private boolean clockRunning = false;
    private Runnable ticker;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_practice);

        qCounter = (TextView) findViewById(R.id.qCounter);
        question = (TextView) findViewById(R.id.question);
        explanation = (TextView) findViewById(R.id.explanation);
        feedback = (TextView) findViewById(R.id.feedback);
        tvTime = (TextView) findViewById(R.id.tvTime);
        btnExplain = (Button) findViewById(R.id.btnExplain);
        btnHint = (Button) findViewById(R.id.btnHint);
        btnNext = (Button) findViewById(R.id.btnNext);
        hintText = (TextView) findViewById(R.id.hintText);
        opts[0] = (Button) findViewById(R.id.opt0);
        opts[1] = (Button) findViewById(R.id.opt1);
        opts[2] = (Button) findViewById(R.id.opt2);
        opts[3] = (Button) findViewById(R.id.opt3);

        buildList();
        // a rotation must not start a new set: keep the questions that were on screen
        if (b != null && b.getStringArray("ids") != null) {
            String[] ids = b.getStringArray("ids");
            list.clear();
            Bank bank = Bank.get(this);
            for (int i = 0; i < ids.length; i++) {
                Q q = bank.byId(ids[i]);
                if (q != null) list.add(q);
            }
        }
        if (list.isEmpty()) {
            finish();
            return;
        }
        solved = new boolean[list.size()];
        revealed = new boolean[list.size()];
        attempted = new boolean[list.size()];
        wrongPick = new boolean[list.size()][4];
        if (b != null) restore(b);

        for (int i = 0; i < 4; i++) {
            final int k = i;
            opts[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onOption(k); }
            });
        }
        btnExplain.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleExplanation(); }
        });
        btnHint.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleHint(); }
        });
        findViewById(R.id.btnPrev).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go(-1); }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go(1); }
        });
        findViewById(R.id.btnMenu).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        findViewById(R.id.btnReset).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmReset(); }
        });

        applyScale();
        render();
    }

    /** Puts back the answers, the place and the clock after a rotation. */
    private void restore(Bundle b) {
        index = Math.max(0, Math.min(b.getInt("index", 0), list.size() - 1));
        accumulated = Math.max(0, b.getInt("elapsed", 0));
        hintIndex = b.getInt("hintIndex", -1);
        boolean[] sv = b.getBooleanArray("solved");
        if (sv != null && sv.length == solved.length) solved = sv;
        boolean[] rv = b.getBooleanArray("revealed");
        if (rv != null && rv.length == revealed.length) revealed = rv;
        boolean[] at = b.getBooleanArray("attempted");
        if (at != null && at.length == attempted.length) attempted = at;
        boolean[] wr = b.getBooleanArray("wrong");
        if (wr != null && wr.length == wrongPick.length * 4) {
            for (int i = 0; i < wrongPick.length; i++) {
                for (int k = 0; k < 4; k++) wrongPick[i][k] = wr[i * 4 + k];
            }
        }
    }

    private void buildList() {
        Bank bank = Bank.get(this);
        String idsJson = getIntent().getStringExtra(EXTRA_IDS);
        if (idsJson != null && idsJson.length() > 0) {
            wrongSet = true;
            try {
                JSONArray a = new JSONArray(idsJson);
                for (int i = 0; i < a.length(); i++) {
                    Q q = bank.byId(a.optString(i, ""));
                    if (q != null) list.add(q);
                }
            } catch (Exception ignored) { }
            return;
        }
        // a fresh set each time Start is pressed, from the choices on the start screen
        list.addAll(Practice.build(bank, prefs.practiceCount(), prefs.practiceOrder(),
                System.currentTimeMillis()));
    }

    // ---------- clock ----------

    private void startClock() {
        if (clockRunning) return;
        clockRunning = true;
        startedAt = android.os.SystemClock.elapsedRealtime();
        ticker = new Runnable() {
            @Override public void run() {
                if (!clockRunning) return;
                updateClock();
                h.postDelayed(this, 1000);
            }
        };
        h.postDelayed(ticker, 200);
    }

    private void stopClock() {
        if (!clockRunning) return;
        accumulated += (int) ((android.os.SystemClock.elapsedRealtime() - startedAt) / 1000L);
        clockRunning = false;
        if (ticker != null) h.removeCallbacks(ticker);
    }

    private int elapsed() {
        int total = accumulated;
        if (clockRunning) total += (int) ((android.os.SystemClock.elapsedRealtime() - startedAt) / 1000L);
        return Math.max(0, total);
    }

    private void updateClock() {
        if (tvTime == null) return;
        int secs = elapsed();
        tvTime.setText(Ui.mmss(secs));
        tvTime.setContentDescription(getString(R.string.time_used, Ui.spoken(this, secs)));
    }

    private void resetClock() {
        clockRunning = false;
        if (ticker != null) h.removeCallbacks(ticker);
        accumulated = 0;
        startClock();
        updateClock();
    }

    // ---------- drawing ----------

    private void render() {
        Q q = list.get(index);
        String counter = getString(R.string.question_of, index + 1, list.size());
        qCounter.setText(counter);
        String shown = Series.format(q.question);
        question.setText(shown);
        question.setContentDescription(Series.spoken(this, q.question));

        boolean answered = solved[index] || revealed[index];
        for (int i = 0; i < 4; i++) {
            Button bt = opts[i];
            bt.setText(q.options[i]);
            bt.setEnabled(true);
            bt.setBackgroundResource(R.drawable.btn_primary);
            bt.setContentDescription(getString(R.string.option_n, i + 1, q.options[i]));
            if (answered) {
                if (i == q.answerIndex) {
                    bt.setBackgroundResource(R.drawable.btn_option_correct);
                    bt.setContentDescription(getString(R.string.option_n_correct, i + 1, q.options[i]));
                } else {
                    bt.setEnabled(false);
                    if (wrongPick[index][i]) {
                        bt.setBackgroundResource(R.drawable.btn_option_wrong);
                        bt.setContentDescription(getString(R.string.option_n_wrong, i + 1, q.options[i]));
                    }
                }
            } else if (wrongPick[index][i]) {
                bt.setEnabled(false);
                bt.setBackgroundResource(R.drawable.btn_option_wrong);
                bt.setContentDescription(getString(R.string.option_n_wrong, i + 1, q.options[i]));
            }
        }

        if (hintIndex == index) {
            hintText.setText(getString(Hint.res(q.patternType)));
            hintText.setVisibility(View.VISIBLE);
            btnHint.setText(R.string.hide_hint);
        } else {
            hintText.setText("");
            hintText.setVisibility(View.GONE);
            btnHint.setText(R.string.show_hint);
        }

        if (revealed[index]) {
            explanation.setText(getString(R.string.explanation_text, q.options[q.answerIndex], q.logic));
            explanation.setVisibility(View.VISIBLE);
            btnExplain.setText(R.string.hide_explanation);
        } else {
            explanation.setText("");
            explanation.setVisibility(View.GONE);
            btnExplain.setText(R.string.show_explanation);
        }

        // on the last question the Next button finishes the set
        btnNext.setText(index >= list.size() - 1 ? R.string.practice_finish : R.string.next);
        updateClock();
    }

    // ---------- actions ----------

    private void onOption(int k) {
        Q q = list.get(index);
        if (solved[index] || revealed[index]) {
            say(feedback, getString(R.string.fb_already_right));
            return;
        }
        attempted[index] = true;
        if (k == q.answerIndex) {
            solved[index] = true;
            if (sounds != null) sounds.correct();
            render();
            say(feedback, getString(R.string.fb_correct) + " " + getString(R.string.fb_press_explain_hint));
        } else {
            wrongPick[index][k] = true;
            if (sounds != null) sounds.wrong();
            render();
            say(feedback, getString(R.string.fb_wrong));
        }
    }

    private void toggleExplanation() {
        revealed[index] = !revealed[index];
        render();
        if (revealed[index]) {
            // focus the explanation so TalkBack reads the whole answer and working, however long
            explanation.requestFocus();
        } else {
            say(feedback, getString(R.string.fb_explain_hidden));
        }
    }

    /** One short hint, from the question's pattern type. Practice only; a test never shows one. */
    private void toggleHint() {
        if (hintIndex == index) {
            hintIndex = -1;
            render();
            // the button now says Show hint, so its own label tells him the hint is gone
            btnHint.requestFocus();
            return;
        }
        hintIndex = index;
        render();
        hintText.requestFocus();
    }

    private void go(int delta) {
        int next = index + delta;
        if (next < 0) {
            say(feedback, getString(R.string.fb_first));
            return;
        }
        if (next >= list.size()) {
            finishSet();
            return;
        }
        index = next;
        feedback.setText("");
        render();
    }

    private int attemptedCount() {
        int n = 0;
        for (int i = 0; i < attempted.length; i++) if (attempted[i]) n++;
        return n;
    }

    private void finishSet() {
        stopClock();
        Intent it = new Intent(this, PracticeSummaryActivity.class);
        it.putExtra(PracticeSummaryActivity.E_ATTEMPTED, attemptedCount());
        it.putExtra(PracticeSummaryActivity.E_TOTAL, list.size());
        it.putExtra(PracticeSummaryActivity.E_SECONDS, elapsed());
        startActivity(it);
        finish();
    }

    private void confirmReset() {
        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.reset_practice_title)
                .setMessage(R.string.reset_practice_msg)
                .setPositiveButton(R.string.reset_confirm, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        index = 0;
                        hintIndex = -1;
                        for (int i = 0; i < solved.length; i++) {
                            solved[i] = false;
                            revealed[i] = false;
                            attempted[i] = false;
                            for (int k = 0; k < 4; k++) wrongPick[i][k] = false;
                        }
                        feedback.setText("");
                        resetClock();
                        render();
                        say(feedback, getString(R.string.reset_done));
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (list.isEmpty() || solved == null) return;
        String[] ids = new String[list.size()];
        for (int i = 0; i < list.size(); i++) ids[i] = list.get(i).id;
        out.putStringArray("ids", ids);
        out.putInt("index", index);
        out.putInt("elapsed", elapsed());
        out.putInt("hintIndex", hintIndex);
        out.putBooleanArray("solved", solved);
        out.putBooleanArray("revealed", revealed);
        out.putBooleanArray("attempted", attempted);
        boolean[] flat = new boolean[wrongPick.length * 4];
        for (int i = 0; i < wrongPick.length; i++) {
            for (int k = 0; k < 4; k++) flat[i * 4 + k] = wrongPick[i][k];
        }
        out.putBooleanArray("wrong", flat);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        if (sounds == null) sounds = new Sounds(this);
        startClock();
        updateClock();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopClock();
        if (sounds != null) {
            sounds.release();
            sounds = null;
        }
    }
}
