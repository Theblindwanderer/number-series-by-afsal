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
 * correct, a hint and the working on demand. The set is saved after every answer, so it
 * survives the app closing, a call arriving, or Android killing the app.
 */
public class PracticeActivity extends BaseActivity {

    public static final String EXTRA_IDS = "ids";

    private final List<Q> list = new ArrayList<Q>();
    private PracticeState st;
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
        if (list.isEmpty()) {
            finish();
            return;
        }
        if (b != null) restoreFromBundle(b);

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

    /**
     * The questions on screen: the wrong ones from a report, or the saved session, or a new
     * set built from the start screen choices.
     */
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
            st = PracticeState.create(list);
            return;
        }
        st = PracticeState.fromJson(prefs.practiceStateRaw());
        if (st != null) {
            for (int i = 0; i < st.ids.length; i++) {
                Q q = bank.byId(st.ids[i]);
                if (q != null) list.add(q);
            }
            if (!list.isEmpty() && list.size() == st.size()) {
                index = Math.max(0, Math.min(st.index, list.size() - 1));
                return;
            }
            prefs.clearPracticeState();
            st = null;
        }
        list.addAll(Practice.build(bank, prefs.practiceCount(), prefs.practiceOrder(),
                System.currentTimeMillis()));
        st = PracticeState.create(list);
        prefs.savePracticeState(st);
    }

    /** Saves the place, the answers and the clock after every change. */
    private void save() {
        if (st == null) return;
        st.index = index;
        st.elapsed = elapsed();
        prefs.savePracticeState(st);
    }

    private void restoreFromBundle(Bundle b) {
        String[] ids = b.getStringArray("ids");
        if (ids != null) {
            List<Q> keep = new ArrayList<Q>();
            Bank bank = Bank.get(this);
            for (int i = 0; i < ids.length; i++) {
                Q q = bank.byId(ids[i]);
                if (q != null) keep.add(q);
            }
            if (keep.size() == list.size()) list.clear();
            if (list.isEmpty()) list.addAll(keep);
        }
        index = Math.max(0, Math.min(b.getInt("index", index), list.size() - 1));
        st.elapsed = Math.max(0, b.getInt("elapsed", st.elapsed));
        hintIndex = b.getInt("hintIndex", -1);
        boolean[] sv = b.getBooleanArray("solved");
        if (sv != null && sv.length == st.solved.length) st.solved = sv;
        boolean[] rv = b.getBooleanArray("revealed");
        if (rv != null && rv.length == st.revealed.length) st.revealed = rv;
        boolean[] at = b.getBooleanArray("attempted");
        if (at != null && at.length == st.attempted.length) st.attempted = at;
        boolean[] wr = b.getBooleanArray("wrong");
        if (wr != null && wr.length == st.wrong.length * 4) {
            for (int i = 0; i < st.wrong.length; i++) {
                for (int k = 0; k < 4; k++) st.wrong[i][k] = wr[i * 4 + k];
            }
        }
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
        st.elapsed += (int) ((android.os.SystemClock.elapsedRealtime() - startedAt) / 1000L);
        clockRunning = false;
        if (ticker != null) h.removeCallbacks(ticker);
    }

    private int elapsed() {
        int total = st == null ? 0 : st.elapsed;
        if (clockRunning) total += (int) ((android.os.SystemClock.elapsedRealtime() - startedAt) / 1000L);
        return Math.max(0, total);
    }

    private void updateClock() {
        if (tvTime == null) return;
        int secs = elapsed();
        tvTime.setText(Ui.mmss(secs));
        tvTime.setContentDescription(getString(R.string.time_used, Ui.spoken(this, secs)));
    }

    // ---------- drawing ----------

    private void render() {
        Q q = list.get(index);
        qCounter.setText(getString(R.string.question_of, index + 1, list.size()));
        question.setText(Series.format(q.question));
        question.setContentDescription(Series.spoken(this, q.question));

        boolean answered = st.solved[index] || st.revealed[index];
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
                    if (st.wrong[index][i]) {
                        bt.setBackgroundResource(R.drawable.btn_option_wrong);
                        bt.setContentDescription(getString(R.string.option_n_wrong, i + 1, q.options[i]));
                    }
                }
            } else if (st.wrong[index][i]) {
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

        if (st.revealed[index]) {
            explanation.setText(getString(R.string.explanation_text, q.options[q.answerIndex], q.logic));
            explanation.setVisibility(View.VISIBLE);
            btnExplain.setText(R.string.hide_explanation);
        } else {
            explanation.setText("");
            explanation.setVisibility(View.GONE);
            btnExplain.setText(R.string.show_explanation);
        }

        btnNext.setText(index >= list.size() - 1 ? R.string.practice_finish : R.string.next);
        updateClock();
    }

    // ---------- actions ----------

    private void onOption(int k) {
        Q q = list.get(index);
        if (st.solved[index] || st.revealed[index]) {
            say(feedback, getString(R.string.fb_already_right));
            return;
        }
        st.attempted[index] = true;
        if (k == q.answerIndex) {
            st.solved[index] = true;
            if (sounds != null) sounds.correct();
            render();
            save();
            say(feedback, getString(R.string.fb_correct) + " " + getString(R.string.fb_press_explain_hint));
        } else {
            st.wrong[index][k] = true;
            if (sounds != null) sounds.wrong();
            render();
            save();
            say(feedback, getString(R.string.fb_wrong));
        }
    }

    private void toggleExplanation() {
        st.revealed[index] = !st.revealed[index];
        render();
        save();
        if (st.revealed[index]) {
            explanation.requestFocus();
        } else {
            say(feedback, getString(R.string.fb_explain_hidden));
        }
    }

    private void toggleHint() {
        if (hintIndex == index) {
            hintIndex = -1;
            render();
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
        save();
    }

    private int attemptedCount() {
        int n = 0;
        for (int i = 0; i < st.attempted.length; i++) if (st.attempted[i]) n++;
        return n;
    }

    private void finishSet() {
        stopClock();
        int seconds = elapsed();
        int attempted = attemptedCount();
        int total = list.size();
        prefs.clearPracticeState();
        Intent it = new Intent(this, PracticeSummaryActivity.class);
        it.putExtra(PracticeSummaryActivity.E_ATTEMPTED, attempted);
        it.putExtra(PracticeSummaryActivity.E_TOTAL, total);
        it.putExtra(PracticeSummaryActivity.E_SECONDS, seconds);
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
                        for (int i = 0; i < st.solved.length; i++) {
                            st.solved[i] = false;
                            st.revealed[i] = false;
                            st.attempted[i] = false;
                            for (int k = 0; k < 4; k++) st.wrong[i][k] = false;
                        }
                        st.elapsed = 0;
                        clockRunning = false;
                        if (ticker != null) h.removeCallbacks(ticker);
                        startClock();
                        feedback.setText("");
                        render();
                        save();
                        say(feedback, getString(R.string.reset_done));
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (list.isEmpty() || st == null) return;
        String[] ids = new String[list.size()];
        for (int i = 0; i < list.size(); i++) ids[i] = list.get(i).id;
        out.putStringArray("ids", ids);
        out.putInt("index", index);
        out.putInt("elapsed", elapsed());
        out.putInt("hintIndex", hintIndex);
        out.putBooleanArray("solved", st.solved);
        out.putBooleanArray("revealed", st.revealed);
        out.putBooleanArray("attempted", st.attempted);
        boolean[] flat = new boolean[st.wrong.length * 4];
        for (int i = 0; i < st.wrong.length; i++) {
            for (int k = 0; k < 4; k++) flat[i * 4 + k] = st.wrong[i][k];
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
        save();
        if (sounds != null) {
            sounds.release();
            sounds = null;
        }
    }
}
