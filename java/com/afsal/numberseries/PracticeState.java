package com.afsal.numberseries;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** A practice set in progress: the questions, the place, the answers and the clock. */
public class PracticeState {

    public String[] ids = new String[0];
    public int index = 0;
    public boolean[] solved = new boolean[0];
    public boolean[] revealed = new boolean[0];
    public boolean[] attempted = new boolean[0];
    public boolean[][] wrong = new boolean[0][4];
    public int elapsed = 0;

    public static PracticeState create(List<Q> list) {
        PracticeState s = new PracticeState();
        s.ids = new String[list.size()];
        for (int i = 0; i < list.size(); i++) s.ids[i] = list.get(i).id;
        s.solved = new boolean[list.size()];
        s.revealed = new boolean[list.size()];
        s.attempted = new boolean[list.size()];
        s.wrong = new boolean[list.size()][4];
        s.index = 0;
        s.elapsed = 0;
        return s;
    }

    public int size() {
        return ids == null ? 0 : ids.length;
    }

    public String toJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("index", index);
            o.put("elapsed", elapsed);
            JSONArray ida = new JSONArray();
            for (int i = 0; i < ids.length; i++) ida.put(ids[i]);
            o.put("ids", ida);
            o.put("solved", bools(solved));
            o.put("revealed", bools(revealed));
            o.put("attempted", bools(attempted));
            JSONArray w = new JSONArray();
            for (int i = 0; i < wrong.length; i++) w.put(bools(wrong[i]));
            o.put("wrong", w);
            return o.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static PracticeState fromJson(String body) {
        if (body == null || body.length() == 0) return null;
        try {
            JSONObject o = new JSONObject(body);
            JSONArray ida = o.optJSONArray("ids");
            if (ida == null || ida.length() == 0) return null;
            PracticeState s = new PracticeState();
            int n = ida.length();
            s.ids = new String[n];
            for (int i = 0; i < n; i++) s.ids[i] = ida.optString(i, "");
            s.index = o.optInt("index", 0);
            s.elapsed = o.optInt("elapsed", 0);
            s.solved = readBools(o.optJSONArray("solved"), n);
            s.revealed = readBools(o.optJSONArray("revealed"), n);
            s.attempted = readBools(o.optJSONArray("attempted"), n);
            s.wrong = new boolean[n][4];
            JSONArray w = o.optJSONArray("wrong");
            if (w != null) {
                for (int i = 0; i < n && i < w.length(); i++) {
                    JSONArray row = w.optJSONArray(i);
                    if (row == null) continue;
                    for (int k = 0; k < 4 && k < row.length(); k++) s.wrong[i][k] = row.optBoolean(k, false);
                }
            }
            if (s.index < 0 || s.index >= n) s.index = 0;
            return s;
        } catch (Exception e) {
            return null;
        }
    }

    private static JSONArray bools(boolean[] a) {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < a.length; i++) arr.put(a[i]);
        return arr;
    }

    private static boolean[] readBools(JSONArray a, int n) {
        boolean[] out = new boolean[n];
        if (a == null) return out;
        for (int i = 0; i < n && i < a.length(); i++) out[i] = a.optBoolean(i, false);
        return out;
    }
}
