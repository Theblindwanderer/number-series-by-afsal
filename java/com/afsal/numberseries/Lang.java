package com.afsal.numberseries;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

/** Applies the chosen language to every activity before its resources are read. */
public class Lang {

    public static String currentCode(Context base) {
        try {
            SharedPreferences sp = base.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE);
            String code = sp.getString(Prefs.K_LANG, "en");
            return code == null || code.length() == 0 ? "en" : code;
        } catch (Exception e) {
            return "en";
        }
    }

    public static Context wrap(Context base) {
        String code = currentCode(base);
        if (code.equals("en")) return base;
        Locale l = new Locale(code);
        Locale.setDefault(l);
        Configuration c = new Configuration(base.getResources().getConfiguration());
        if (Build.VERSION.SDK_INT >= 24) {
            c.setLocale(l);
        } else {
            c.locale = l;
        }
        c.setLayoutDirection(l);
        return base.createConfigurationContext(c);
    }

    /**
     * True when the interface for this language has actually been translated.
     * values-ml, values-hi and values-ta carry ui_translated = false until the
     * translations are in, so the app can say so instead of silently staying English.
     */
    public static boolean isTranslated(Context c, String code) {
        if (code == null || code.equals("en")) return true;
        try {
            Configuration cfg = new Configuration(c.getResources().getConfiguration());
            Locale l = new Locale(code);
            if (Build.VERSION.SDK_INT >= 24) cfg.setLocale(l); else cfg.locale = l;
            Resources r = c.createConfigurationContext(cfg).getResources();
            return r.getBoolean(R.bool.ui_translated);
        } catch (Exception e) {
            return false;
        }
    }
}
