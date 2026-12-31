package com.afsal.numberseries;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/**
 * Test mode, laid out like a computer based exam.
 * Top bar: Close Test, question number, remaining time.
 * Bottom: Previous, Clear Response, Mark for Review, Save and Next, Question Palette, Submit Test.
 * One attempt per question: Save and Next locks the answer. The timer runs for the whole test.
 */
public class TestActivity extends BaseActivity {

    private final List<Q> list = new ArrayList<Q>();
    private TestState st;
    private Sounds sounds;

    private TextView tvNum, tvTime, question, feedback;
    private final Button[] opts = new Button[4];
    private Button btnClose, btnPrev, btnClear, btnMark, btnSaveNext, btnPalette, btnSubmitTest;

    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean finished = false;
    private long questionStart = 0;
    private boolean did50 = false, did90 = false;
    private Runnable ticker;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_test);

        tvNum = (TextView) findViewById(R.id.tvNum);
        tvTime = (TextView) findViewById(R.id.tvTime);
        question = (TextView) findViewById(R.id.question);
        feedback = (TextView) findViewById(R.id.feedback);
        btnClose = (Button) findViewById(R.id.btnClose);
        btnPrev = (Button) findViewById(R.id.btnPrev);
        btnClear = (Button) findViewById(R.id.btnClear);
        btnMark = (Button) findViewById(R.id.btnMark);
        btnSaveNext = (Button) findViewById(R.id.btnSaveNext);
        btnPalette = (Button) findViewById(R.id.btnPalette);
        btnSubmitTest = (Button) findViewById(R.id.btnSubmitTest);
        opts[0] = (Button) findViewById(R.id.opt0);
        opts[1] = (Button) findViewById(R.id.opt1);
        opts[2] = (Button) findViewById(R.id.opt2);
        opts[3] = (Button) findViewById(R.id.opt3);

        st = TestState.fromJson(prefs.testStateRaw());
        if (st == null) {
            finish();
            return;
        }
        Bank bank = Bank.get(this);
        for (int i = 0; i < st.ids.length; i++) {
            Q q = bank.byId(st.ids[i]);
            if (q != null) list.add(q);
        }
        if (list.isEmpty()) {
            prefs.clearTestState();
            finish();
            return;
        }
        if (list.size() < st.count) {
            // the bank changed under a saved test (for example a new question set): drop it
            prefs.clearTestState();
            android.widget.Toast.makeText(this, R.string.test_state_stale, android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (st.index < 0 || st.index >= st.count) st.index = 0;
        TestState.clampClock(st);
        st.remaining = Math.max(0, Math.min(st.remaining, st.totalSeconds));

        for (int i = 0; i < 4; i++) {
            final int k = i;
            opts[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onOption(k); }
            });
        }
        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (st.index > 0) { st.index--; prefs.saveTestState(st); feedback.setText(""); render(); } }
        });
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onClear(); }
        });
        btnMark.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onMark(); }
        });
        btnSaveNext.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onSaveNext(); }
        });
        btnPalette.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { showPalette(); }
        });
        btnSubmitTest.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmSubmit(); }
        });
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmClose(); }
        });
        findViewById(R.id.btnReset).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { confirmReset(); }
        });

        did50 = st.timerOn && st.remaining <= st.totalSeconds / 2;
        did90 = st.timerOn && st.remaining <= Math.max(1, st.totalSeconds / 10);

        // TalkBack reads the question, then the four options, then the controls;
        // the top bar (close, number, clock) is last in the traversal.
        if (android.os.Build.VERSION.SDK_INT >= 22) {
            View bar = findViewById(R.id.bar);
            if (bar != null) bar.setAccessibilityTraversalAfter(R.id.btnSubmitTest);
        }

        applyScale();
        render();
        startTicker();
    }

    // ---------- timer ----------

    private void startTicker() {
        ticker = new Runnable() {
            @Override public void run() {
                if (finished) return;
                if (st.timerOn) {
                    st.remaining = remainingFromClock();
                    if (st.remaining <= 0) {
                        st.remaining = 0;
                        updateTime();
                        timeUp();
                        return;
                    }
                    if (!did50 && st.remaining <= st.totalSeconds / 2) {
                        did50 = true;
                        beeps(2);
                        say(feedback, getString(R.string.fb_half_time) + " "
                                + getString(R.string.time_left, Ui.spoken(TestActivity.this, st.remaining)));
                    }
                    if (!did90 && st.remaining <= Math.max(1, st.totalSeconds / 10)) {
                        did90 = true;
                        beeps(3);
                        say(feedback, getString(R.string.fb_ninety) + " "
                                + getString(R.string.time_left, Ui.spoken(TestActivity.this, st.remaining)));
                    }
                }
                updateTime();
                h.postDelayed(this, 1000);
            }
        };
        h.postDelayed(ticker, 1000);
    }

    private int remainingFromClock() {
        if (st.endsAt <= 0) return Math.max(0, Math.min(st.remaining, st.totalSeconds));
        long ms = st.endsAt - System.currentTimeMillis();
        int secs = (int) Math.ceil(ms / 1000.0);
        if (secs < 0) secs = 0;
        if (secs > st.totalSeconds) secs = st.totalSeconds;
        return secs;
    }

    private int elapsedFromClock() {
        int base = Math.max(0, st.elapsed);
        if (st.startWall > 0) base += (int) ((System.currentTimeMillis() - st.startWall) / 1000L);
        return Math.max(0, base);
    }

    private void syncClock() {
        if (st == null) return;
        if (st.timerOn) {
            st.remaining = remainingFromClock();
            st.endsAt = 0;
        } else {
            st.elapsed = elapsedFromClock();
            st.startWall = 0;
        }
    }

    private void beeps(int n) {
        for (int i = 0; i < n; i++) {
            h.postDelayed(new Runnable() {
                @Override public void run() {
                    if (!finished && sounds != null) sounds.timerBeep();
                }
            }, i * 300L);
        }
    }

    private void timeUp() {
        beeps(4);
        say(feedback, getString(R.string.fb_time_up));
        h.postDelayed(new Runnable() {
            @Override public void run() { finishTest(true); }
        }, 1800);
    }

    private void updateTime() {
        if (st.timerOn) {
            int left = remainingFromClock();
            tvTime.setText(Ui.mmss(left));
            tvTime.setContentDescription(getString(R.string.time_left, Ui.spoken(this, left)));
        } else {
            int used = elapsedFromClock();
            tvTime.setText(Ui.mmss(used));
            tvTime.setContentDescription(getString(R.string.time_used, Ui.spoken(this, used)));
        }
    }

    // ---------- drawing ----------

    private void render() {
        questionStart = android.os.SystemClock.elapsedRealtime();
        Q q = list.get(st.index);
        String num = getString(R.string.num_of, st.index + 1, st.count);
        tvNum.setText(num);
        tvNum.setContentDescription(getString(R.string.question_of, st.index + 1, st.count));
        String shown = Series.format(q.question);
        question.setText(shown);
        question.setContentDescription(Series.spoken(this, q.question));

        boolean locked = st.submitted[st.index];
        for (int i = 0; i < 4; i++) {
            Button bt = opts[i];
            bt.setText(q.options[i]);
            bt.setEnabled(!locked);
            bt.setBackgroundResource(R.drawable.btn_primary);
            bt.setContentDescription(getString(R.string.option_n, i + 1, q.options[i]));
            if (!locked && st.chosen[st.index] == i) {
                bt.setBackgroundResource(R.drawable.btn_option_pending);
                bt.setContentDescription(getString(R.string.option_n_pending, i + 1, q.options[i]));
            }
            if (locked && st.chosen[st.index] == i) {
                // a test never shows whether an answer was right until the test ends
                bt.setBackgroundResource(R.drawable.btn_option_saved);
                bt.setContentDescription(getString(R.string.option_n, i + 1, q.options[i]) + " "
                        + getString(R.string.fb_locked));
            }
        }
        btnPrev.setEnabled(st.index > 0);
        btnClear.setEnabled(!locked && st.chosen[st.index] >= 0);
        if (st.marked[st.index]) {
            btnMark.setText(R.string.unmark_for_review);
            btnMark.setContentDescription(getString(R.string.unmark_for_review));
        } else {
            btnMark.setText(R.string.mark_for_review);
            btnMark.setContentDescription(getString(R.string.mark_for_review));
        }
        updateTime();
    }

    // ---------- actions ----------

    private void onOption(int i) {
        if (st.submitted[st.index]) return;
        st.chosen[st.index] = i;
        prefs.saveTestState(st);
        render();
        say(feedback, getString(R.string.fb_pending,
                getString(R.string.option_n, i + 1, list.get(st.index).options[i])));
    }

    private void onClear() {
        if (st.submitted[st.index]) {
            say(feedback, getString(R.string.fb_cannot_clear));
            return;
        }
        if (st.chosen[st.index] < 0) {
            say(feedback, getString(R.string.fb_choose_first));
            return;
        }
        st.chosen[st.index] = -1;
        prefs.saveTestState(st);
        render();
        say(feedback, getString(R.string.fb_cleared));
    }

    /** Mark for review, then move on to the next question by itself. */
    private void onMark() {
        st.marked[st.index] = !st.marked[st.index];
        boolean marked = st.marked[st.index];
        if (!marked) {
            prefs.saveTestState(st);
            render();
            say(feedback, getString(R.string.fb_unmarked));
            return;
        }
        if (st.index >= st.count - 1) {
            prefs.saveTestState(st);
            render();
            say(feedback, getString(R.string.fb_marked) + " " + getString(R.string.fb_last));
            return;
        }
        st.index++;
        prefs.saveTestState(st);
        render();
        say(feedback, getString(R.string.fb_marked) + " "
                + getString(R.string.question_of, st.index + 1, st.count));
    }

    private void onSaveNext() {
        if (st.submitted[st.index]) {
            moveOn();
            return;
        }
        if (st.chosen[st.index] < 0) {
            say(feedback, getString(R.string.fb_choose_first));
            return;
        }
        saveCurrent();
        h.postDelayed(new Runnable() {
            @Override public void run() {
                if (finished) return;
                if (st.index >= st.count - 1) {
                    if (allAnswered()) {
                        say(feedback, getString(R.string.fb_all_answered));
                        h.postDelayed(new Runnable() {
                            @Override public void run() { finishTest(false); }
                        }, 1200);
                    } else {
                        confirmSubmit();
                    }
                } else {
                    st.index++;
                    prefs.saveTestState(st);
                    feedback.setText("");
                    render();
                }
            }
        }, 900);
    }

    private void moveOn() {
        if (st.index < st.count - 1) {
            st.index++;
            prefs.saveTestState(st);
            feedback.setText("");
            render();
        } else {
            confirmSubmit();
        }
    }

    private void saveCurrent() {
        int c = st.chosen[st.index];
        if (questionStart > 0) {
            int secs = (int) ((android.os.SystemClock.elapsedRealtime() - questionStart) / 1000L);
            if (secs < 1) secs = 1;
            st.seconds[st.index] = secs;
        }
        st.submitted[st.index] = true;
        Q q = list.get(st.index);
        // the score is counted here, but nothing about correctness is shown or sounded
        if (c == q.answerIndex) st.correct++;
        prefs.saveTestState(st);
        render();
        say(feedback, getString(R.string.fb_saved));
    }

    private boolean allAnswered() {
        for (int i = 0; i < st.count; i++) if (!st.submitted[i]) return false;
        return true;
    }

    private int answeredCount() {
        int n = 0;
        for (int i = 0; i < st.count; i++) if (st.submitted[i]) n++;
        return n;
    }

    // ---------- palette ----------

    private String statusOf(int i) {
        boolean a = st.submitted[i];
        boolean m = st.marked[i];
        if (a && m) return getString(R.string.status_answered_marked);
        if (a) return getString(R.string.status_answered);
        if (m) return getString(R.string.status_marked);
        return getString(R.string.status_not_answered);
    }

    private void showPalette() {
        final Dialog d = new Dialog(this);
        d.setTitle(R.string.palette_title);
        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        for (int i = 0; i < st.count; i++) {
            final int idx = i;
            Button b = new Button(this);
            String status = statusOf(i);
            b.setText(getString(R.string.palette_entry, i + 1, status));
            String cd = getString(R.string.cd_palette_entry, i + 1, status);
            if (i == st.index) cd = cd + " " + getString(R.string.palette_current);
            b.setContentDescription(cd);
            b.setTextSize(17);
            b.setAllCaps(false);
            b.setMinHeight(Ui.dp(this, 56));
            b.setTextColor(0xFFFFFFFF);
            // answered is a plain saved colour, marked is the review colour, so the two
            // never look alike, and neither says anything about being right
            if (st.submitted[i]) {
                b.setBackgroundResource(R.drawable.btn_option_saved);
            } else if (st.marked[i]) {
                b.setBackgroundResource(R.drawable.btn_option_pending);
            } else {
                b.setBackgroundResource(R.drawable.btn_primary);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(this, 8);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    st.index = idx;
                    prefs.saveTestState(st);
                    d.dismiss();
                    feedback.setText("");
                    render();
                    // land on the question so TalkBack reads it straight away
                    question.requestFocus();
                }
            });
            ll.addView(b);
        }
        Button close = new Button(this);
        close.setText(R.string.cancel);
        close.setAllCaps(false);
        close.setTextSize(18);
        close.setMinHeight(Ui.dp(this, 56));
        close.setBackgroundResource(R.drawable.btn_secondary);
        close.setTextColor(getResources().getColor(R.color.secondary_text));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(this, 16);
        close.setLayoutParams(clp);
        close.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { d.dismiss(); }
        });
        ll.addView(close);
        sv.addView(ll);
        d.setContentView(sv);
        d.show();
    }

    // ---------- closing ----------

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_test_title)
                .setMessage(R.string.reset_test_msg)
                .setPositiveButton(R.string.reset_confirm, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) {
                        finished = true;
                        if (ticker != null) h.removeCallbacks(ticker);
                        prefs.clearTestState();
                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmSubmit() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_submit_title)
                .setMessage(getString(R.string.confirm_submit_msg, answeredCount(), st.count, st.count - answeredCount()))
                .setPositiveButton(R.string.yes_submit, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) { finishTest(false); }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmClose() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_close_title)
                .setMessage(R.string.confirm_close_msg)
                .setPositiveButton(R.string.close_test, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface di, int w) {
                        prefs.saveTestState(st);
                        finished = true;
                        say(feedback, getString(R.string.fb_closed));
                        h.postDelayed(new Runnable() {
                            @Override public void run() { finish(); }
                        }, 900);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void finishTest(final boolean timeUp) {
        if (finished) return;
        finished = true;
        if (ticker != null) h.removeCallbacks(ticker);

        int wrong = 0, unanswered = 0;
        JSONArray wids = new JSONArray();
        for (int i = 0; i < st.count && i < list.size(); i++) {
            Q q = list.get(i);
            if (!st.submitted[i]) {
                unanswered++;
            } else if (st.chosen[i] != q.answerIndex) {
                wrong++;
                wids.put(q.id);
            }
        }
        int usedSeconds = st.timerOn ? (st.totalSeconds - remainingFromClock()) : elapsedFromClock();
        if (usedSeconds < 0) usedSeconds = 0;
        History.add(this, record(wrong, unanswered, usedSeconds));
        if (st.daily) {
            prefs.setDailyDone(TestStartActivity.today());
            prefs.bumpDailyCompleted();
        }

        prefs.clearTestState();

        final Intent it = new Intent(this, ResultActivity.class);
        it.putExtra(ResultActivity.E_LEVEL, st.level);
        it.putExtra(ResultActivity.E_TOTAL, st.count);
        it.putExtra(ResultActivity.E_CORRECT, st.correct);
        it.putExtra(ResultActivity.E_WRONG, wrong);
        it.putExtra(ResultActivity.E_UNANSWERED, unanswered);
        it.putExtra(ResultActivity.E_ELAPSED, usedSeconds);
        it.putExtra(ResultActivity.E_WRONG_IDS, wids.toString());
        it.putExtra(ResultActivity.E_IDS, st.ids);
        it.putExtra(ResultActivity.E_CHOSEN, st.chosen);
        it.putExtra(ResultActivity.E_SUBMITTED, st.submitted);
        it.putExtra(ResultActivity.E_SECONDS, st.seconds);

        h.postDelayed(new Runnable() {
            @Override public void run() {
                startActivity(it);
                finish();
            }
        }, timeUp ? 1700 : 300);
    }

    /** One compact record for the history: counts, time, and per type numbers. No question text. */
    private History.Record record(int wrong, int unanswered, int usedSeconds) {
        History.Record rec = new History.Record();
        rec.when = System.currentTimeMillis();
        rec.count = st.count;
        rec.correct = st.correct;
        rec.wrong = wrong;
        rec.unattempted = unanswered;
        rec.seconds = usedSeconds;
        java.util.Map<String, History.TypeStat> byType =
                new java.util.LinkedHashMap<String, History.TypeStat>();
        for (int i = 0; i < st.count && i < list.size(); i++) {
            if (!st.submitted[i]) continue;
            Q q = list.get(i);
            String type = q.patternType == null || q.patternType.length() == 0 ? "mixed" : q.patternType;
            History.TypeStat ts = byType.get(type);
            if (ts == null) {
                ts = new History.TypeStat();
                ts.type = type;
                byType.put(type, ts);
            }
            ts.attempted++;
            ts.seconds += Math.max(0, st.seconds[i]);
            if (st.chosen[i] == q.answerIndex) ts.correct++;
        }
        rec.types.addAll(byType.values());
        return rec;
    }

    @Override
    public void onBackPressed() {
        if (finished) {
            super.onBackPressed();
            return;
        }
        confirmClose();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        if (sounds == null) sounds = new Sounds(this);
        if (!finished && st != null) {
            if (st.timerOn) st.endsAt = System.currentTimeMillis() + (long) st.remaining * 1000L;
            else st.startWall = System.currentTimeMillis();
            updateTime();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!finished && st != null) {
            syncClock();
            prefs.saveTestState(st);
        }
        if (sounds != null) {
            sounds.release();
            sounds = null;
        }
    }
}
