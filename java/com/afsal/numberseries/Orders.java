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

    public static String name(Context c, int mode) {
        String[] l = labels(c);
        if (mode < 0 || mode >= l.length) return l[0];
        return l[mode];
    }
}
