package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/** Practice: try again until correct, explanation on demand, no timer. */
public class PracticeActivity extends BaseActivity {

    public static final String EXTRA_IDS = "ids";

    private final List<Q> list = new ArrayList<Q>();
    private boolean[] solved;
    private boolean[] revealed;
    private boolean[][] wrongPick;
    private int index = 0;
    private boolean wrongSet = false;
    private Sounds sounds;

    private TextView qCounter, question, explanation, feedback;
    private final Button[] opts = new Button[4];
    private Button btnExplain;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_practice);

        qCounter = (TextView) findViewById(R.id.qCounter);
        question = (TextView) findViewById(R.id.question);
        explanation = (TextView) findViewById(R.id.explanation);
        feedback = (TextView) findViewById(R.id.feedback);
        btnExplain = (Button) findViewById(R.id.btnExplain);
        opts[0] = (Button) findViewById(R.id.opt0);
        opts[1] = (Button) findViewById(R.id.opt1);
        opts[2] = (Button) findViewById(R.id.opt2);
        opts[3] = (Button) findViewById(R.id.opt3);

        buildList();
        if (list.isEmpty()) {
            finish();
            return;
        }
        solved = new boolean[list.size()];
        revealed = new boolean[list.size()];
        wrongPick = new boolean[list.size()][4];
        if (!wrongSet) {
            index = prefs.practiceIndex();
            if (index < 0 || index >= list.size()) index = 0;
        }

        for (int i = 0; i < 4; i++) {
            final int k = i;
            opts[i].setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { onOption(k); }
            });
        }
        btnExplain.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { toggleExplanation(); }
        });
        findViewById(R.id.btnPrev).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { go(-1); }
        });
        findViewById(R.id.btnNext).setOnClickListener(new View.OnClickListener() {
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
        List<Integer> all = new ArrayList<Integer>();
        for (int i = 0; i < bank.size(); i++) all.add(i);
        int mode = prefs.practiceOrder();
        long seed = (mode == Bank.ORDER_SHUFFLE) ? System.currentTimeMillis() : prefs.practiceSeed();
        List<Integer> order = bank.order(all, seed, mode);
        for (int i = 0; i < order.size(); i++) list.add(bank.at(order.get(i)));
    }

    private void confirmReset() {
        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.reset_practice_title)
                .setMessage(R.string.reset_practice_msg)
                .setPositiveButton(R.string.reset_confirm, new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        prefs.setPracticeIndex(0);
                        prefs.newPracticeSeed();
                        index = 0;
                        for (int i = 0; i < solved.length; i++) {
                            solved[i] = false;
                            revealed[i] = false;
                            for (int k = 0; k < 4; k++) wrongPick[i][k] = false;
                        }
                        feedback.setText("");
                        render();
                        say(feedback, getString(R.string.reset_done));
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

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

        if (revealed[index]) {
            explanation.setText(getString(R.string.explanation_text, q.options[q.answerIndex], q.logic));
            explanation.setVisibility(View.VISIBLE);
            btnExplain.setText(R.string.hide_explanation);
        } else {
            explanation.setText("");
            explanation.setVisibility(View.GONE);
            btnExplain.setText(R.string.show_explanation);
        }
    }

    private void onOption(int k) {
        Q q = list.get(index);
        if (solved[index] || revealed[index]) {
            say(feedback, getString(R.string.fb_already_right));
            return;
        }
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

    private void go(int delta) {
        int next = index + delta;
        if (next < 0) {
            say(feedback, getString(R.string.fb_first));
            return;
        }
        if (next >= list.size()) {
            say(feedback, getString(R.string.fb_last));
            return;
        }
        index = next;
        if (!wrongSet) prefs.setPracticeIndex(index);
        feedback.setText("");
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        if (sounds == null) sounds = new Sounds(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!wrongSet) prefs.setPracticeIndex(index);
        if (sounds != null) {
            sounds.release();
            sounds = null;
        }
    }
}
