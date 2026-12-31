package com.afsal.numberseries;

/**
 * One short hint per pattern type, chosen from the question's type rather than written
 * per question. A hint points at the method and never gives the answer away.
 */
public class Hint {

    public static int res(String patternType) {
        String t = patternType == null ? "" : patternType.trim().toLowerCase();
        if (t.equals("increasing difference")) return R.string.hint_increasing;
        if (t.equals("constant difference")) return R.string.hint_constant;
        if (t.equals("multiplication")) return R.string.hint_multiplication;
        if (t.equals("square or cube based")) return R.string.hint_square_cube;
        if (t.equals("alternating")) return R.string.hint_alternating;
        return R.string.hint_mixed;
    }
}
