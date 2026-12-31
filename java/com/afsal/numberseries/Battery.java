package com.afsal.numberseries;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Toast;

/**
 * Opens this app's own battery optimisation page, so the reminder is not held back. When that
 * page cannot be opened the system list is tried, and when neither opens he is told where to
 * look instead.
 */
public class Battery {

    /** Whether the phone already lets this app run without battery saving. */
    public static boolean exempt(Context c) {
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(c.getPackageName());
        } catch (Exception e) {
            return false;
        }
    }

    /** This app's own page first, the system list after it, and the spoken fallback last. */
    public static void open(Context c) {
        if (own(c)) return;
        if (list(c)) return;
        try {
            Toast.makeText(c, R.string.battery_no_settings, Toast.LENGTH_LONG).show();
        } catch (Exception ignored) { }
    }

    private static boolean own(Context c) {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + c.getPackageName()));
            c.startActivity(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean list(Context c) {
        try {
            c.startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
