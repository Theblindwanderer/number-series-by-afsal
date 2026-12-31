package com.afsal.numberseries;

import android.content.Context;

/** The six question orders, and their names. */
public class Orders {

    public static String[] labels(Context c) {
        return new String[]{
                c.getString(R.string.order_mixed),
                c.getString(R.string.order_shuffle),
                c.getString(R.string.order_easy_medium_hard),
                c.getString(R.string.order_hard_medium_easy),
                c.getString(R.string.order_medium_hard_easy),
                c.getString(R.string.order_hard_easy_medium)
        };
    }

    /** The six practice orders: easy to hard, hard to easy, the three single levels, shuffle. */
    public static String[] practiceLabels(Context c) {
        return new String[]{
                c.getString(R.string.order_easy_medium_hard),
                c.getString(R.string.order_hard_medium_easy),
                c.getString(R.string.order_easy_only),
                c.getString(R.string.order_medium_only),
                c.getString(R.string.order_hard_only),
                c.getString(R.string.order_shuffle)
        };
    }

    public static String practiceName(Context c, int mode) {
        String[] l = practiceLabels(c);
        if (mode < 0 || mode >= l.length) return l[0];
        return l[mode];
    }

    public static String name(Context c, int mode) {
        String[] l = labels(c);
        if (mode < 0 || mode >= l.length) return l[0];
        return l[mode];
    }
}
