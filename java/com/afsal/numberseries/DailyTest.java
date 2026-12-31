package com.afsal.numberseries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Builds the ten question daily test.
 *
 * The first seven daily tests he finishes are ten questions mixed across the whole syllabus,
 * with no weak type weighting at all: there is not enough evidence yet, and he asked for the
 * weighting not to start straight away. From the eighth finished daily test on, the pattern
 * types he gets wrong most often take a share that grows one question at a time, and only as
 * fast as the evidence behind it grows. It never takes more than half the test.
 *
 * Daily tests are counted one by one, not by calendar days, so a missed day is not progress
 * he did not make.
 */
public class DailyTest {

    public static final int COUNT = 10;

    /** The daily tests that are mixed only, before any weak weighting starts. */
    public static final int MIXED_ONLY = 7;

    /** Answers behind the picture that buy one more weak question. */
    public static final int ANSWERS_PER_SLOT = 40;

    /** Below this many answers a pattern type is never called weak. */
    public static final int MIN_ANSWERS = 20;

    /** The most weak questions in one test: never more than half. */
    public static final int MAX_WEAK = COUNT / 2;

    public static List<String> pick(Bank bank, List<History.Record> history, long seed, int dailyCompleted) {
        String[] types = new String[bank.size()];
        for (int i = 0; i < bank.size(); i++) types[i] = bank.at(i).patternType;
        List<Integer> chosen = pickIndices(types, history, seed, dailyCompleted);
        List<String> ids = new ArrayList<String>();
        for (int i = 0; i < chosen.size(); i++) ids.add(bank.at(chosen.get(i)).id);
        return ids;
    }

    /** Total answers across the saved history. */
    public static int attempts(List<History.Record> history) {
        int answers = 0;
        if (history == null) return 0;
        for (int i = 0; i < history.size(); i++) {
            History.Record rec = history.get(i);
            for (int k = 0; k < rec.types.size(); k++) answers += rec.types.get(k).attempted;
        }
        return answers;
    }

    /**
     * How many of the ten come from the weak types. Nothing for the first seven daily tests,
     * then one more question per daily test and one more per forty answers, whichever is
     * slower, up to half the test.
     */
    public static int weakSlots(int dailyCompleted, int answers) {
        if (dailyCompleted < MIXED_ONLY || answers < MIN_ANSWERS) return 0;
        int byTests = dailyCompleted - (MIXED_ONLY - 1);   // the eighth test brings the first one
        int byAnswers = answers / ANSWERS_PER_SLOT;
        int slots = Math.min(byTests, byAnswers);
        if (slots > MAX_WEAK) slots = MAX_WEAK;
        return slots < 0 ? 0 : slots;
    }

    /** The selection itself, over pattern types only, so it can be checked without a phone. */
    public static List<Integer> pickIndices(String[] types, List<History.Record> history, long seed, int dailyCompleted) {
        Random r = new Random(seed);
        List<Integer> all = new ArrayList<Integer>();
        for (int i = 0; i < types.length; i++) all.add(i);
        Collections.shuffle(all, r);

        Map<String, int[]> byType = new HashMap<String, int[]>();  // {attempted, wrong}
        int answers = 0;
        if (history != null) {
            for (int i = 0; i < history.size(); i++) {
                History.Record rec = history.get(i);
                for (int k = 0; k < rec.types.size(); k++) {
                    History.TypeStat ts = rec.types.get(k);
                    int[] v = byType.get(ts.type);
                    if (v == null) { v = new int[2]; byType.put(ts.type, v); }
                    v[0] += ts.attempted;
                    v[1] += ts.attempted - ts.correct;
                    answers += ts.attempted;
                }
            }
        }

        int wantWeak = weakSlots(dailyCompleted, answers);

        List<String> weak = new ArrayList<String>();
        if (wantWeak > 0) {
            List<Map.Entry<String, int[]>> entries = new ArrayList<Map.Entry<String, int[]>>(byType.entrySet());
            Collections.sort(entries, new Comparator<Map.Entry<String, int[]>>() {
                @Override public int compare(Map.Entry<String, int[]> a, Map.Entry<String, int[]> b) {
                    return b.getValue()[1] - a.getValue()[1];
                }
            });
            for (int i = 0; i < entries.size(); i++) {
                if (entries.get(i).getValue()[1] > 0) weak.add(entries.get(i).getKey());
            }
        }
        if (weak.isEmpty()) wantWeak = 0;

        LinkedHashSet<Integer> picked = new LinkedHashSet<Integer>();

        // the weak share, one from each weak type in turn, worst type first
        if (wantWeak > 0) {
            Map<String, List<Integer>> weakPool = new LinkedHashMap<String, List<Integer>>();
            for (int i = 0; i < weak.size(); i++) weakPool.put(weak.get(i), new ArrayList<Integer>());
            for (int i = 0; i < all.size(); i++) {
                String t = types[all.get(i)];
                List<Integer> bucket = t == null ? null : weakPool.get(t);
                if (bucket != null) bucket.add(all.get(i));
            }
            boolean more = true;
            while (picked.size() < wantWeak && more) {
                more = false;
                for (List<Integer> bucket : weakPool.values()) {
                    if (picked.size() >= wantWeak) break;
                    if (!bucket.isEmpty()) { picked.add(bucket.remove(0)); more = true; }
                }
            }
        }

        // the rest spread across every type, one from each in turn
        Map<String, List<Integer>> buckets = new LinkedHashMap<String, List<Integer>>();
        for (int i = 0; i < all.size(); i++) {
            int idx = all.get(i);
            String t = types[idx] == null ? "mixed" : types[idx];
            List<Integer> bucket = buckets.get(t);
            if (bucket == null) { bucket = new ArrayList<Integer>(); buckets.put(t, bucket); }
            bucket.add(idx);
        }
        boolean added = true;
        while (picked.size() < COUNT && added) {
            added = false;
            for (List<Integer> bucket : buckets.values()) {
                if (picked.size() >= COUNT) break;
                for (int k = 0; k < bucket.size(); k++) {
                    int idx = bucket.get(k);
                    if (!picked.contains(idx)) { picked.add(idx); added = true; break; }
                }
            }
        }
        // anything left, if the bank is very small
        for (int i = 0; i < all.size() && picked.size() < COUNT; i++) picked.add(all.get(i));

        return new ArrayList<Integer>(picked);
    }
}
