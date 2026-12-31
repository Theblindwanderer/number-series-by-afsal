package com.afsal.numberseries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Builds the ten question daily test: five from the pattern types he gets wrong most
 * often, five mixed across everything. With no usable history, all ten are mixed.
 */
public class DailyTest {

    public static final int COUNT = 10;

    public static List<String> pick(Bank bank, List<History.Record> history, long seed) {
        String[] types = new String[bank.size()];
        for (int i = 0; i < bank.size(); i++) types[i] = bank.at(i).patternType;
        List<Integer> chosen = pickIndices(types, history, seed);
        List<String> ids = new ArrayList<String>();
        for (int i = 0; i < chosen.size(); i++) ids.add(bank.at(chosen.get(i)).id);
        return ids;
    }

    /** The selection itself, over pattern types only, so it can be checked without a phone. */
    public static List<Integer> pickIndices(String[] types, List<History.Record> history, long seed) {
        Random r = new Random(seed);
        List<Integer> all = new ArrayList<Integer>();
        for (int i = 0; i < types.length; i++) all.add(i);
        Collections.shuffle(all, r);

        Map<String, int[]> byType = new HashMap<String, int[]>();  // {attempted, wrong}
        int attempts = 0;
        if (history != null) {
            for (int i = 0; i < history.size(); i++) {
                History.Record rec = history.get(i);
                for (int k = 0; k < rec.types.size(); k++) {
                    History.TypeStat ts = rec.types.get(k);
                    int[] v = byType.get(ts.type);
                    if (v == null) { v = new int[2]; byType.put(ts.type, v); }
                    v[0] += ts.attempted;
                    v[1] += ts.attempted - ts.correct;
                    attempts += ts.attempted;
                }
            }
        }

        List<String> weak = new ArrayList<String>();
        // only call a type weak when there is enough behind it to mean something
        if (attempts >= 20) {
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

        LinkedHashSet<Integer> picked = new LinkedHashSet<Integer>();
        int wantWeak = weak.isEmpty() ? 0 : COUNT / 2;

        // five from the weak types, spread across them
        if (wantWeak > 0) {
            List<Integer> pool = new ArrayList<Integer>();
            for (int i = 0; i < all.size(); i++) {
                String t = types[all.get(i)];
                if (t != null && weak.contains(t)) pool.add(all.get(i));
            }
            Collections.shuffle(pool, r);
            for (int i = 0; i < pool.size() && picked.size() < wantWeak; i++) picked.add(pool.get(i));
        }

        // the rest spread across every type, one from each in turn
        Map<String, List<Integer>> buckets = new java.util.LinkedHashMap<String, List<Integer>>();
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
