package com.afsal.numberseries;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * One compact record per finished test, newest first, in one small file in the app's own
 * storage. Question text is never stored: only counts, time, and the per pattern type
 * numbers the report already works with. The oldest records are dropped past 50.
 */
public class History {

    public static final int MAX = 50;
    private static final String FILE = "test-history.json";

    public static class TypeStat {
        public String type = "";
        public int attempted = 0;
        public int correct = 0;
        public int seconds = 0;
    }

    public static class Record {
        public long when = 0L;
        public int count = 0;
        public int correct = 0;
        public int wrong = 0;
        public int unattempted = 0;
        public int seconds = 0;
        public List<TypeStat> types = new ArrayList<TypeStat>();

        public int percent() {
            return count > 0 ? Math.round(correct * 100f / count) : 0;
        }
    }

    public static List<Record> load(Context c) {
        File f = new File(c.getFilesDir(), FILE);
        if (!f.exists()) return new ArrayList<Record>();
        FileInputStream in = null;
        try {
            in = new FileInputStream(f);
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return fromJson(new String(bo.toByteArray(), "UTF-8"));
        } catch (Exception e) {
            // a damaged file must never stop the app: start again with an empty history
            return new ArrayList<Record>();
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) { }
        }
    }

    /** The stored form: a plain JSON array, newest first. */
    public static String toJson(List<Record> all) {
        JSONArray arr = new JSONArray();
        try {
            for (int i = 0; i < all.size(); i++) {
                Record r = all.get(i);
                JSONObject o = new JSONObject();
                o.put("when", r.when);
                o.put("count", r.count);
                o.put("correct", r.correct);
                o.put("wrong", r.wrong);
                o.put("unattempted", r.unattempted);
                o.put("seconds", r.seconds);
                JSONArray t = new JSONArray();
                for (int k = 0; k < r.types.size(); k++) {
                    TypeStat ts = r.types.get(k);
                    JSONObject to = new JSONObject();
                    to.put("type", ts.type);
                    to.put("attempted", ts.attempted);
                    to.put("correct", ts.correct);
                    to.put("seconds", ts.seconds);
                    t.put(to);
                }
                o.put("types", t);
                arr.put(o);
            }
        } catch (Exception ignored) { }
        return arr.toString();
    }

    public static List<Record> fromJson(String body) {
        List<Record> out = new ArrayList<Record>();
        if (body == null) return out;
        try {
            JSONArray arr = new JSONArray(body);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Record r = new Record();
                r.when = o.optLong("when", 0L);
                r.count = o.optInt("count", 0);
                r.correct = o.optInt("correct", 0);
                r.wrong = o.optInt("wrong", 0);
                r.unattempted = o.optInt("unattempted", 0);
                r.seconds = o.optInt("seconds", 0);
                JSONArray t = o.optJSONArray("types");
                if (t != null) {
                    for (int k = 0; k < t.length(); k++) {
                        JSONObject to = t.getJSONObject(k);
                        TypeStat ts = new TypeStat();
                        ts.type = to.optString("type", "");
                        ts.attempted = to.optInt("attempted", 0);
                        ts.correct = to.optInt("correct", 0);
                        ts.seconds = to.optInt("seconds", 0);
                        r.types.add(ts);
                    }
                }
                out.add(r);
            }
        } catch (Exception e) {
            return new ArrayList<Record>();
        }
        return out;
    }

    public static void add(Context c, Record r) {
        if (r == null) return;
        List<Record> all = load(c);
        all.add(0, r);
        while (all.size() > MAX) all.remove(all.size() - 1);
        save(c, all);
    }

    private static void save(Context c, List<Record> all) {
        String body = toJson(all);
        FileOutputStream out = null;
        try {
            File tmp = new File(c.getFilesDir(), FILE + ".tmp");
            out = new FileOutputStream(tmp);
            out.write(body.getBytes("UTF-8"));
            out.close();
            out = null;
            File real = new File(c.getFilesDir(), FILE);
            if (!tmp.renameTo(real)) {
                FileOutputStream direct = new FileOutputStream(real);
                direct.write(body.getBytes("UTF-8"));
                direct.close();
            }
        } catch (Exception ignored) {
        } finally {
            try { if (out != null) out.close(); } catch (Exception ignored) { }
        }
    }

    /** Average percentage of n records starting at from, or -1 when there are not enough. */
    public static int averageOf(List<Record> all, int from, int n) {
        if (n <= 0 || all.size() < from + n) return -1;
        int sum = 0;
        for (int i = from; i < from + n; i++) sum += all.get(i).percent();
        return Math.round((float) sum / n);
    }

    public static final int NEED_MORE = 0;
    public static final int IMPROVING = 1;
    public static final int STEADY = 2;
    public static final int SLIPPING = 3;

    /**
     * A move has to be more than five percentage points either way. In a 20 question test
     * one question is five points, so a single question is not called an improvement.
     */
    public static final int MOVE = 5;

    /** Compares the last three tests with the three before them. */
    public static int verdict(List<Record> all) {
        if (all.size() < 6) return NEED_MORE;
        int last = averageOf(all, 0, 3);
        int before = averageOf(all, 3, 3);
        if (last > before + MOVE) return IMPROVING;
        if (last < before - MOVE) return SLIPPING;
        return STEADY;
    }

    /** The best percentage among the saved tests, or null when there are none. */
    public static Record best(List<Record> all) {
        Record best = null;
        for (int i = 0; i < all.size(); i++) {
            if (best == null || all.get(i).percent() > best.percent()) best = all.get(i);
        }
        return best;
    }

    /** Average percentage of the newest n records, or -1 when there are fewer than n. */
    public static int average(List<Record> all, int n) {
        if (all.size() < n || n <= 0) return -1;
        int sum = 0;
        for (int i = 0; i < n; i++) sum += all.get(i).percent();
        return Math.round((float) sum / n);
    }
}
