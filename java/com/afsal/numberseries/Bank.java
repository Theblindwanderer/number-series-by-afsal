package com.afsal.numberseries;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Loads the question bank from assets/questions_en.json.
 * The file name is keyed by language so a translated bank (questions_ml.json, ...)
 * drops in without touching the code.
 */
public class Bank {
    private static Bank instance;

    private final List<Q> all = new ArrayList<Q>();
    public int total = 0;
    public int fromPapers = 0;
    public int written = 0;
    public int yearMin = 0;
    public int yearMax = 0;
    private final Map<String, Q> byId = new HashMap<String, Q>();

    public static synchronized Bank get(Context c) {
        String want = langOf(c);
        if (instance == null || !want.equals(instance.lang)) instance = new Bank(c, want);
        return instance;
    }

    private static String langOf(Context c) {
        try {
            return c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE)
                    .getString(Prefs.K_LANG, "en");
        } catch (Exception e) {
            return "en";
        }
    }

    private final String lang;

    /** Loads the bank off the UI thread, then calls done on the UI thread. */
    public static void load(Context c, final Runnable done) {
        final Context app = c.getApplicationContext();
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    get(app);
                } catch (Throwable e) {
                    instance = null;
                }
                if (done != null) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(done);
                }
            }
        });
        t.setPriority(Thread.NORM_PRIORITY - 1);
        t.start();
    }

    public static boolean isLoaded() {
        return instance != null;
    }

    private Bank(Context c, String lang) {
        this.lang = lang;
        try {
            if (!loadFile(c, "questions_" + lang + ".json") && !lang.equals("en")) {
                loadFile(c, "questions_en.json");
            }
        } catch (Exception e) {
            throw new RuntimeException("Question bank failed to load", e);
        }
    }

    /** Loads one bank file; returns false when it is missing, broken or empty. */
    private boolean loadFile(Context c, String file) {
        InputStream in = null;
        try {
            in = c.getAssets().open(file);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            String body = new String(bo.toByteArray(), "UTF-8").trim();
            JSONArray arr;
            if (body.startsWith("[")) {
                arr = new JSONArray(body);
            } else {
                arr = new JSONObject(body).getJSONArray("questions");
            }
            if (arr.length() == 0) return false;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Q q = new Q(o);
                all.add(q);
                byId.put(q.id, q);
                String exam = o.optString("exam", "");
                int year = o.optInt("year", 0);
                boolean ours = exam.toLowerCase().contains("original")
                        || exam.toLowerCase().contains("written");
                if (ours) {
                    written++;
                } else {
                    fromPapers++;
                    if (year > 0) {
                        if (yearMin == 0 || year < yearMin) yearMin = year;
                        if (year > yearMax) yearMax = year;
                    }
                }
            }
            total = all.size();
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
        }
    }

    public int size() {
        return all.size();
    }

    public Q at(int i) {
        return all.get(i);
    }

    public Q byId(String id) {
        return byId.get(id);
    }

    public static final int ORDER_MIXED = 0;
    public static final int ORDER_SHUFFLE = 1;
    public static final int ORDER_EMH = 2;
    public static final int ORDER_HME = 3;
    public static final int ORDER_MHE = 4;
    public static final int ORDER_HEM = 5;

    /** Applies one of the six question orders. */
    public List<Integer> order(List<Integer> indices, long seed, int mode) {
        List<Integer> copy = new ArrayList<Integer>(indices);
        if (mode == ORDER_SHUFFLE) {
            shuffleList(copy, new Random(seed));
            return copy;
        }
        if (mode == ORDER_MIXED) {
            return interleaved(copy, seed);
        }
        List<Integer> easy = new ArrayList<Integer>();
        List<Integer> medium = new ArrayList<Integer>();
        List<Integer> hard = new ArrayList<Integer>();
        for (int i = 0; i < copy.size(); i++) {
            int idx = copy.get(i);
            String d = all.get(idx).difficulty;
            if ("easy".equals(d)) easy.add(idx);
            else if ("hard".equals(d)) hard.add(idx);
            else medium.add(idx);
        }
        Random r = new Random(seed);
        shuffleList(easy, r);
        shuffleList(medium, r);
        shuffleList(hard, r);
        List<Integer> out = new ArrayList<Integer>();
        int[] seq;
        if (mode == ORDER_EMH) seq = new int[]{0, 1, 2};
        else if (mode == ORDER_HME) seq = new int[]{2, 1, 0};
        else if (mode == ORDER_MHE) seq = new int[]{1, 2, 0};
        else if (mode == ORDER_HEM) seq = new int[]{2, 0, 1};
        else seq = new int[]{0, 1, 2};
        for (int b = 0; b < seq.length; b++) {
            List<Integer> bucket = seq[b] == 0 ? easy : (seq[b] == 1 ? medium : hard);
            out.addAll(bucket);
        }
        return out;
    }

    /**
     * Easy, medium and hard interleaved, so a session feels like an exam rather than a
     * ramp from easy to hard. Order is reproducible for a given seed.
     */
    public List<Integer> interleaved(List<Integer> indices, long seed) {
        List<Integer> easy = new ArrayList<Integer>();
        List<Integer> medium = new ArrayList<Integer>();
        List<Integer> hard = new ArrayList<Integer>();
        for (int i = 0; i < indices.size(); i++) {
            int idx = indices.get(i);
            String d = all.get(idx).difficulty;
            if ("easy".equals(d)) easy.add(idx);
            else if ("hard".equals(d)) hard.add(idx);
            else medium.add(idx);
        }
        Random r = new Random(seed);
        shuffleList(easy, r);
        shuffleList(medium, r);
        shuffleList(hard, r);

        int[] total = {easy.size(), medium.size(), hard.size()};
        int[] used = {0, 0, 0};
        int n = total[0] + total[1] + total[2];
        List<Integer> out = new ArrayList<Integer>();
        for (int k = 0; k < n; k++) {
            int best = -1;
            double bestScore = -Double.MAX_VALUE;
            for (int b = 0; b < 3; b++) {
                if (used[b] >= total[b]) continue;
                // how far this bucket is behind the share it should have had by now
                double score = (double) (k + 1) * total[b] / n - used[b];
                if (score > bestScore) {
                    bestScore = score;
                    best = b;
                }
            }
            if (best < 0) break;
            if (best == 0) out.add(easy.get(used[0]++));
            else if (best == 1) out.add(medium.get(used[1]++));
            else out.add(hard.get(used[2]++));
        }
        return out;
    }

    private static void shuffleList(List<Integer> list, Random r) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = list.get(i);
            list.set(i, list.get(j));
            list.set(j, t);
        }
    }

    /** A reproducible shuffle: the same seed always gives the same order. */
    public List<Integer> shuffledOrder(long seed) {
        List<Integer> idx = new ArrayList<Integer>();
        for (int i = 0; i < all.size(); i++) idx.add(i);
        Random r = new Random(seed);
        for (int i = idx.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = idx.get(i);
            idx.set(i, idx.get(j));
            idx.set(j, t);
        }
        return idx;
    }
}
