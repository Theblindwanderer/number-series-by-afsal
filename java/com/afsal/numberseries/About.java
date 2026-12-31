package com.afsal.numberseries;

import android.content.Context;

public class About {
    public static String version(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "1.0";
        }
    }

    public static int versionCode(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionCode;
        } catch (Exception e) {
            return 0;
        }
    }

    public static String text(Context c) {
        Bank b = Bank.get(c);
        return c.getString(R.string.about_app_body,
                b.yearMin, b.yearMax, b.fromPapers, b.written, b.total);
    }
}
