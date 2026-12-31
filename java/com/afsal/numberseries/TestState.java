package com.afsal.numberseries;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** A test in progress: which questions, which answers, how much time is left. */
public class TestState {
    public int level = 1;
    public int count = 20;
    public int rate = 10;
    public int index = 0;
    public int correct = 0;
    public int totalSeconds = 0;
    public int remaining = 0;
    public int elapsed = 0;
    public boolean timerOn = true;
    public boolean daily = false;
    public long endsAt = 0;      // wall clock when the test clock runs out
    public long startWall = 0;   // wall clock when this stretch of counting began
    public String[] ids = new String[0];
    public int[] chosen = new int[0];
    public boolean[] submitted = new boolean[0];
    public boolean[] marked = new boolean[0];
    public int[] seconds = new int[0];

    /** A state from a list of ids the caller chose, used by the daily ten question test. */
    public static TestState createFromIds(Bank bank, List<String> ids, int rate) {
        TestState s = new TestState();
        s.level = 1;
        s.count = ids.size();
        s.rate = rate;
        s.timerOn = true;
        s.daily = true;
        s.ids = new String[ids.size()];
        for (int i = 0; i < ids.size(); i++) s.ids[i] = ids.get(i);
        s.chosen = new int[s.count];
        Arrays.fill(s.chosen, -1);
        s.submitted = new boolean[s.count];
        s.marked = new boolean[s.count];
        s.seconds = new int[s.count];
        s.totalSeconds = (int) Math.round(s.count * rate * 6.0);
        s.remaining = s.totalSeconds;
        s.elapsed = 0;
        s.endsAt = 0;
        s.startWall = 0;
        return s;
    }

    public static TestState create(Bank bank, int level, int count, int rate, boolean timerOn, int orderMode) {
        TestState s = new TestState();
        s.level = level;
        s.count = count;
        s.rate = rate;
        s.timerOn = timerOn;
        s.ids = new String[count];
        long seed = (long) level * 1000003L + (long) count * 7919L + (long) rate * 31L + 17L;
        Random r = new Random(seed);

        // Take a share of each difficulty, so every level has easy, medium and hard in it,
        // then interleave them below.
        List<Integer> easy = new ArrayList<Integer>();
        List<Integer> medium = new ArrayList<Integer>();
        List<Integer> hard = new ArrayList<Integer>();
        int total = bank.size();
        for (int i = 0; i < total; i++) {
            String d = bank.at(i).difficulty;
            if ("easy".equals(d)) easy.add(i);
            else if ("hard".equals(d)) hard.add(i);
            else medium.add(i);
        }
        int nEasy = total > 0 ? (int) Math.round((double) count * easy.size() / total) : 0;
        int nHard = total > 0 ? (int) Math.round((double) count * hard.size() / total) : 0;
        int nMed = count - nEasy - nHard;
        if (nMed < 0) { nMed = 0; nEasy = Math.min(nEasy, count); nHard = Math.min(nHard, count - nEasy); }
        nEasy = Math.min(nEasy, easy.size());
        nHard = Math.min(nHard, hard.size());
        nMed = Math.min(nMed, medium.size());
        shuffleList(easy, r);
        shuffleList(medium, r);
        shuffleList(hard, r);

        List<Integer> picked = new ArrayList<Integer>();
        for (int i = 0; i < nEasy; i++) picked.add(easy.get(i));
        for (int i = 0; i < nMed; i++) picked.add(medium.get(i));
        for (int i = 0; i < nHard; i++) picked.add(hard.get(i));
        // fill up if rounding left the level short
        for (int i = 0; picked.size() < count && i < total; i++) {
            if (!picked.contains(i)) picked.add(i);
        }

        long orderSeed = (orderMode == Bank.ORDER_SHUFFLE) ? System.currentTimeMillis() : seed + 977L;
        List<Integer> ordered = bank.order(picked, orderSeed, orderMode);
        for (int i = 0; i < ordered.size() && i < count; i++) {
            s.ids[i] = bank.at(ordered.get(i)).id;
        }
        s.chosen = new int[count];
        Arrays.fill(s.chosen, -1);
        s.submitted = new boolean[count];
        s.marked = new boolean[count];
        s.seconds = new int[count];
        // rate is in tenths of a minute: count * rate / 10 minutes = count * rate * 6 seconds
        s.totalSeconds = (int) Math.round(count * rate * 6.0);
        s.remaining = s.totalSeconds;
        s.elapsed = 0;
        s.endsAt = 0;
        s.startWall = 0;
        return s;
    }

    /** The clock can never exceed the rate times the number of questions, whatever was saved. */
    public static void clampClock(TestState s) {
        int expect = (int) Math.round(s.count * s.rate * 6.0);
        if (expect < 0) expect = 0;
        if (s.totalSeconds != expect) s.totalSeconds = expect;
        if (s.remaining > s.totalSeconds) s.remaining = s.totalSeconds;
        if (s.remaining < 0) s.remaining = 0;
        if (s.elapsed < 0) s.elapsed = 0;
    }

    private static void shuffleList(List<Integer> list, Random r) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = list.get(i);
            list.set(i, list.get(j));
            list.set(j, t);
        }
    }

    public String toJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("level", level);
            o.put("count", count);
            o.put("rate", rate);
            o.put("index", index);
            o.put("correct", correct);
            o.put("totalSeconds", totalSeconds);
            o.put("remaining", remaining);
            o.put("elapsed", elapsed);
            o.put("timerOn", timerOn);
            o.put("daily", daily);
            o.put("endsAt", endsAt);
            o.put("startWall", startWall);
            JSONArray a = new JSONArray();
            for (int i = 0; i < ids.length; i++) a.put(ids[i]);
            o.put("ids", a);
            JSONArray c = new JSONArray();
            for (int i = 0; i < chosen.length; i++) c.put(chosen[i]);
            o.put("chosen", c);
            JSONArray s = new JSONArray();
            for (int i = 0; i < submitted.length; i++) s.put(submitted[i]);
            o.put("submitted", s);
            JSONArray m = new JSONArray();
            for (int i = 0; i < marked.length; i++) m.put(marked[i]);
            o.put("marked", m);
            JSONArray sec = new JSONArray();
            for (int i = 0; i < seconds.length; i++) sec.put(seconds[i]);
            o.put("seconds", sec);
            return o.toString();
        } catch (Exception e) {
            return null;
        }
    }

    public static TestState fromJson(String raw) {
        if (raw == null || raw.length() == 0) return null;
        try {
            JSONObject o = new JSONObject(raw);
            TestState s = new TestState();
            s.level = o.optInt("level", 1);
            s.count = o.optInt("count", 20);
            s.rate = o.optInt("rate", 10);
            s.index = o.optInt("index", 0);
            s.correct = o.optInt("correct", 0);
            s.totalSeconds = o.optInt("totalSeconds", 0);
            s.remaining = o.optInt("remaining", 0);
            s.elapsed = o.optInt("elapsed", 0);
            s.timerOn = o.optBoolean("timerOn", true);
            s.daily = o.optBoolean("daily", false);
            s.endsAt = o.optLong("endsAt", 0);
            s.startWall = o.optLong("startWall", 0);
            JSONArray a = o.optJSONArray("ids");
            if (a == null) return null;
            s.ids = new String[a.length()];
            for (int i = 0; i < a.length(); i++) s.ids[i] = a.optString(i, "");
            JSONArray c = o.optJSONArray("chosen");
            s.chosen = new int[s.ids.length];
            Arrays.fill(s.chosen, -1);
            if (c != null) for (int i = 0; i < c.length() && i < s.chosen.length; i++) s.chosen[i] = c.optInt(i, -1);
            JSONArray sub = o.optJSONArray("submitted");
            s.submitted = new boolean[s.ids.length];
            if (sub != null) for (int i = 0; i < sub.length() && i < s.submitted.length; i++) s.submitted[i] = sub.optBoolean(i, false);
            JSONArray mk = o.optJSONArray("marked");
            s.marked = new boolean[s.ids.length];
            if (mk != null) for (int i = 0; i < mk.length() && i < s.marked.length; i++) s.marked[i] = mk.optBoolean(i, false);
            JSONArray sec = o.optJSONArray("seconds");
            s.seconds = new int[s.ids.length];
            if (sec != null) for (int i = 0; i < sec.length() && i < s.seconds.length; i++) s.seconds[i] = sec.optInt(i, 0);
            if (s.count > s.ids.length) s.count = s.ids.length;
            clampClock(s);
            return s;
        } catch (Exception e) {
            return null;
        }
    }
}
