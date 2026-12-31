package com.afsal.numberseries;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Puts commas between the terms of a series so a screen reader announces each term
 * separately with a pause, instead of running the numbers together.
 * The stored question text is never changed; this only formats it for display and speech.
 */
public class Series {

    private static final Pattern NUM = Pattern.compile("^[+\\-\u2212\u2013]?\\d+(?:\\.\\d+)?$");

    public static String format(String s) {
        if (s == null || s.length() == 0) return s;
        String[] toks = s.split(" ");
        // a series whose last term carries the question mark, "... 271 216 117?"
        boolean tailQuestion = false;
        String lastTok = toks[toks.length - 1];
        if (lastTok.length() > 1 && lastTok.endsWith("?")
                && NUM.matcher(clean(lastTok.substring(0, lastTok.length() - 1))).matches()) {
            toks[toks.length - 1] = lastTok.substring(0, lastTok.length() - 1);
            tailQuestion = true;
        }
        int i = toks.length;
        while (i > 0 && isSeries(toks[i - 1])) i--;
        if (toks.length - i < 2) return s;

        List<String> tail = new ArrayList<String>();
        for (int k = i; k < toks.length; k++) {
            String t = clean(toks[k]);
            if (t.length() > 0 && !t.equals(",")) tail.add(t);
        }
        if (tail.size() < 2) return s;

        StringBuilder head = new StringBuilder();
        for (int k = 0; k < i; k++) {
            if (k > 0) head.append(' ');
            head.append(toks[k]);
        }

        StringBuilder out = new StringBuilder();
        if (head.length() > 0) out.append(head).append(' ');
        for (int k = 0; k < tail.size(); k++) {
            if (k > 0) out.append(", ");
            out.append(tail.get(k));
        }
        if (tailQuestion) {
            // the trailing question mark stands for the missing term, so show it as one
            out.append(", ?");
        } else {
            String last = toks[toks.length - 1];
            if (last.endsWith(".") && !last.endsWith("..")) out.append('.');
        }
        return out.toString();
    }

    /** The label a screen reader speaks: commas as above, and "?" said as words. */
    public static String spoken(android.content.Context c, String s) {
        String word = "question mark";
        try {
            word = c.getString(R.string.question_mark_words);
        } catch (Exception ignored) { }
        return spoken(s, word);
    }

    public static String spoken(String s, String questionWord) {
        if (s == null) return "";
        String r = format(s);
        // the placeholder in quotes
        r = r.replace("\u2018?\u2019", questionWord);
        r = r.replace("(?)", questionWord);
        // a question mark stuck to a word ends a sentence, so say it as a full stop
        r = r.replaceAll("(?<=[\\p{L}\\p{N}\\p{M}])\\?", ".");
        // every remaining question mark is a missing term
        r = r.replace("?", " " + questionWord + " ");
        return tidy(r);
    }

    private static String tidy(String s) {
        String r = s.replaceAll("[ \t]{2,}", " ");
        r = r.replace(" ,", ",").replace(" .", ".").replace(" ;", ";");
        return r.trim();
    }

    private static String clean(String t) {
        int end = t.length();
        while (end > 0 && (t.charAt(end - 1) == ',' || t.charAt(end - 1) == ';')) end--;
        return t.substring(0, end);
    }

    private static boolean isSeries(String tok) {
        if (tok.equals(",")) return true;
        String t = clean(tok);
        if (t.equals("?") || t.equals("(?)") || t.equals("\u2018?\u2019")) return true;
        return NUM.matcher(t).matches();
    }
}
