package com.afsal.numberseries;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** Small view helpers: text scaling and spoken durations. */
public class Ui {
    public static void scaleText(View v, float f) {
        if (f == 1.0f || v == null) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            float px = t.getTextSize();
            float density = t.getResources().getDisplayMetrics().scaledDensity;
            if (density > 0) {
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, (px / density) * f);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) scaleText(g.getChildAt(i), f);
        }
    }

    public static String mmss(int seconds) {
        if (seconds < 0) seconds = 0;
        int m = seconds / 60;
        int s = seconds % 60;
        if (s < 10) return m + ":0" + s;
        return m + ":" + s;
    }

    /** Spoken form: "12 minutes 5 seconds". */
    public static String spoken(Context c, int seconds) {
        if (seconds < 0) seconds = 0;
        int h = seconds / 3600;
        int m = (seconds % 3600) / 60;
        int s = seconds % 60;
        if (h > 0) return c.getString(R.string.dur_hour_m, h, m);
        if (m > 0 && s > 0) return c.getString(R.string.dur_h_m, m, s);
        if (m > 0) return c.getString(R.string.dur_m, m);
        return c.getString(R.string.dur_s, s);
    }

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }
}
