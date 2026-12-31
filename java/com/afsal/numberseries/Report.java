package com.afsal.numberseries;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The end of test report. Everything here is computed on the phone from what the test
 * already recorded: which pattern type each question was, how long it took, and whether
 * the answer was right. No network, no model. A line only appears when the numbers
 * actually support it.
 */
public class Report {

    private static final class Stat {
        int n, correct, wrong, seconds;
    }

    public static List<String> build(Context c, Bank bank, String[] ids, int[] chosen,
                                     int[] seconds, boolean[] submitted) {
        List<String> out = new ArrayList<String>();
        if (ids == null || chosen == null || seconds == null || submitted == null) {
            out.add(c.getString(R.string.rep_none));
            return out;
        }

        Map<String, Stat> byType = new HashMap<String, Stat>();
        int answered = 0, wrongTotal = 0, rightTotal = 0;
        int wrongSeconds = 0, rightSeconds = 0;
        int hardTotal = 0, hardWrong = 0;

        for (int i = 0; i < ids.length && i < chosen.length; i++) {
            if (!submitted[i]) continue;
            Q q = bank.byId(ids[i]);
            if (q == null) continue;
            answered++;
            boolean right = chosen[i] == q.answerIndex;
            String type = q.patternType == null ? "mixed" : q.patternType;
            Stat st = byType.get(type);
            if (st == null) {
                st = new Stat();
                byType.put(type, st);
            }
            st.n++;
            st.seconds += Math.max(0, seconds[i]);
            if (right) {
                st.correct++;
                rightTotal++;
                rightSeconds += Math.max(0, seconds[i]);
            } else {
                st.wrong++;
                wrongTotal++;
                wrongSeconds += Math.max(0, seconds[i]);
            }
            if ("hard".equals(q.difficulty)) {
                hardTotal++;
                if (!right) hardWrong++;
            }
        }

        if (answered < 4) {
            out.add(c.getString(R.string.rep_none));
            return out;
        }

        // fastest and slowest types, only where there is more than one type to compare
        String fastType = null, slowType = null;
        double fastAvg = 0, slowAvg = 0;
        int comparable = 0;
        for (Map.Entry<String, Stat> e : byType.entrySet()) {
            if (e.getValue().n >= 2) comparable++;
        }
        if (comparable >= 2) {
            for (Map.Entry<String, Stat> e : byType.entrySet()) {
                Stat st = e.getValue();
                if (st.n < 2) continue;
                double avg = (double) st.seconds / st.n;
                if (fastType == null || avg < fastAvg) {
                    fastType = e.getKey();
                    fastAvg = avg;
                }
                if (slowType == null || avg > slowAvg) {
                    slowType = e.getKey();
                    slowAvg = avg;
                }
            }
            if (fastType != null) {
                out.add(c.getString(R.string.rep_fastest, typeName(c, fastType), Math.round(fastAvg)));
            }
            if (slowType != null && !slowType.equals(fastType)) {
                out.add(c.getString(R.string.rep_slowest, typeName(c, slowType), Math.round(slowAvg)));
            }
        }

        // the type he got wrong most often
        if (wrongTotal >= 2) {
            String worst = null;
            int worstWrong = 0;
            for (Map.Entry<String, Stat> e : byType.entrySet()) {
                if (e.getValue().wrong > worstWrong) {
                    worstWrong = e.getValue().wrong;
                    worst = e.getKey();
                }
            }
            if (worst != null && worstWrong >= 2) {
                out.add(c.getString(R.string.rep_wrong_type, typeName(c, worst)));
            }
        }

        // types he is steady on
        StringBuilder steady = new StringBuilder();
        for (Map.Entry<String, Stat> e : byType.entrySet()) {
            Stat st = e.getValue();
            if (st.n >= 3 && st.wrong == 0 && steady.length() < 60) {
                if (steady.length() > 0) steady.append(", ");
                steady.append(typeName(c, e.getKey()));
            }
        }
        if (steady.length() > 0) {
            out.add(c.getString(R.string.rep_steady, steady.toString()));
        }

        // answering wrong ones faster than right ones: rushing rather than not knowing
        if (wrongTotal >= 2 && rightTotal >= 2) {
            double avgWrong = (double) wrongSeconds / wrongTotal;
            double avgRight = (double) rightSeconds / rightTotal;
            if (avgWrong > 0 && avgWrong < avgRight * 0.7) {
                out.add(c.getString(R.string.rep_rushing,
                        Math.round(avgWrong), Math.round(avgRight)));
            }
        }

        // a run of wrong answers on the hard ones
        if (hardTotal >= 3 && hardWrong >= 2 && (double) hardWrong / hardTotal >= 0.6) {
            out.add(c.getString(R.string.rep_hard, hardWrong, hardTotal));
        }

        if (out.isEmpty()) out.add(c.getString(R.string.rep_none));
        return out;
    }

    public static String typeName(Context c, String patternType) {
        if (patternType == null) return c.getString(R.string.pt_mixed);
        String t = patternType.trim().toLowerCase();
        if (t.equals("increasing difference")) return c.getString(R.string.pt_increasing_difference);
        if (t.equals("constant difference")) return c.getString(R.string.pt_constant_difference);
        if (t.equals("multiplication")) return c.getString(R.string.pt_multiplication);
        if (t.equals("square or cube based")) return c.getString(R.string.pt_square_cube);
        if (t.equals("alternating")) return c.getString(R.string.pt_alternating);
        if (t.equals("mixed")) return c.getString(R.string.pt_mixed);
        return patternType;
    }
}
