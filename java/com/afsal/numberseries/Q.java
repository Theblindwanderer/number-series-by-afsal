package com.afsal.numberseries;

import org.json.JSONArray;
import org.json.JSONObject;

/** One number series question from the shipped bank. */
public class Q {
    public final String id;
    public final String question;
    public final String[] options;
    public final int answerIndex;
    public final String logic;
    public final String difficulty;
    /** Internal only: used by the end of test report. Never shown on a question screen. */
    public final String patternType;

    public Q(JSONObject o) {
        id = o.optString("id", "");
        // exam and year are deliberately not kept: they must never reach a screen
        question = o.optString("question", "");
        JSONArray a = o.optJSONArray("options");
        int n = a == null ? 0 : a.length();
        options = new String[n];
        for (int i = 0; i < n; i++) options[i] = a.optString(i, "");
        answerIndex = o.optInt("answer_index", 0);
        logic = o.optString("logic", "");
        difficulty = o.optString("difficulty", "");
        patternType = o.optString("pattern_type", "mixed");
    }
}
