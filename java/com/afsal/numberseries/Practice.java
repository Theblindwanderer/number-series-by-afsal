package com.afsal.numberseries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds one practice set: how many questions, in what order, from a seed so the same
 * start screen choices can be repeated. Practice never loads the whole bank as a set.
 */
public class Practice {

    public static final int EMH = 0;      // easy to hard
    public static final int HME = 1;      // hard to easy
    public static final int EASY = 2;     // easy only
    public static final int MEDIUM = 3;   // medium only
    public static final int HARD = 4;     // hard only
    public static final int SHUFFLE = 5;  // any difficulty, shuffled

    public static List<Q> build(Bank bank, int count, int mode, long seed) {
        String[] difficulties = new String[bank.size()];
        for (int i = 0; i < bank.size(); i++) difficulties[i] = bank.at(i).difficulty;
        List<Integer> picked = pick(difficulties, count, mode, seed);
        List<Q> out = new ArrayList<Q>();
        for (int i = 0; i < picked.size(); i++) out.add(bank.at(picked.get(i)));
        return out;
    }

    /**
     * The selection itself, over difficulty labels only, so it can be checked without a
     * phone. Returns the positions of the questions in the set, in the order they come.
     */
    public static List<Integer> pick(String[] difficulties, int count, int mode, long seed) {
        List<Integer> easy = new ArrayList<Integer>();
        List<Integer> medium = new ArrayList<Integer>();
        List<Integer> hard = new ArrayList<Integer>();
        for (int i = 0; i < difficulties.length; i++) {
            String d = difficulties[i];
            if ("easy".equals(d)) easy.add(i);
            else if ("hard".equals(d)) hard.add(i);
            else medium.add(i);
        }
        Random r = new Random(seed);
        shuffle(easy, r);
        shuffle(medium, r);
        shuffle(hard, r);

        List<Integer> picked = new ArrayList<Integer>();
        if (mode == EASY) {
            take(picked, easy, count);
        } else if (mode == MEDIUM) {
            take(picked, medium, count);
        } else if (mode == HARD) {
            take(picked, hard, count);
        } else if (mode == SHUFFLE) {
            List<Integer> all = new ArrayList<Integer>();
            for (int i = 0; i < difficulties.length; i++) all.add(i);
            shuffle(all, r);
            take(picked, all, count);
        } else {
            // a share of each difficulty, the way a test is built, then set in order
            int total = difficulties.length;
            int nEasy = total > 0 ? Math.round((float) count * easy.size() / total) : 0;
            int nHard = total > 0 ? Math.round((float) count * hard.size() / total) : 0;
            int nMed = count - nEasy - nHard;
            if (nMed < 0) nMed = 0;
            nEasy = Math.min(nEasy, easy.size());
            nHard = Math.min(nHard, hard.size());
            nMed = Math.min(nMed, medium.size());
            if (mode == HME) {
                take(picked, hard, nHard);
                take(picked, medium, nMed);
                take(picked, easy, nEasy);
            } else {
                take(picked, easy, nEasy);
                take(picked, medium, nMed);
                take(picked, hard, nHard);
            }
            // rounding can leave the set short: top it up from whatever is left
            if (picked.size() < count) {
                List<Integer> rest = new ArrayList<Integer>();
                for (int i = 0; i < difficulties.length; i++) if (!picked.contains(i)) rest.add(i);
                shuffle(rest, r);
                take(picked, rest, count - picked.size());
            }
        }

        return picked;
    }

    private static void take(List<Integer> into, List<Integer> from, int n) {
        for (int i = 0; i < n && i < from.size(); i++) into.add(from.get(i));
    }

    private static void shuffle(List<Integer> list, Random r) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = list.get(i);
            list.set(i, list.get(j));
            list.set(j, t);
        }
    }
}
