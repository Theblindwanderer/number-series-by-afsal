package com.afsal.numberseries;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

/**
 * The daily reminder: one inexact alarm a day at the chosen time, which may arrive up to
 * fifteen minutes late. No exact alarm permission is asked for, by his choice.
 */
public class Reminder {

    public static final String ACTION = "com.afsal.numberseries.DAILY";
    public static final int WINDOW_MINUTES = 15;
    private static final int REQ = 4711;

    public static boolean on(Context c) {
        return prefs(c).getBoolean("reminder_on", false);
    }

    public static void setOn(Context c, boolean v) {
        prefs(c).edit().putBoolean("reminder_on", v).apply();
        if (v) schedule(c); else cancel(c);
    }

    /** Minutes after midnight, default 20:30. */
    public static int minutes(Context c) {
        return prefs(c).getInt("reminder_minutes", 20 * 60 + 30);
    }

    public static void setMinutes(Context c, int v) {
        prefs(c).edit().putInt("reminder_minutes", v).apply();
        if (on(c)) schedule(c);
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(Prefs.NAME, Context.MODE_PRIVATE);
    }

    public static String hhmm(int minutes) {
        int h = (minutes / 60) % 24;
        int m = minutes % 60;
        return h + ":" + (m < 10 ? "0" + m : String.valueOf(m));
    }

    /** The four parts of the day the wording uses. */
    public static int partOfDay(int minutes) {
        int h = (minutes / 60) % 24;
        if (h >= 5 && h < 12) return R.string.window_morning;
        if (h >= 12 && h < 17) return R.string.window_afternoon;
        if (h >= 17 && h < 24) return R.string.window_evening;
        return R.string.window_night;
    }

    /** "between 8:30 and 8:45 in the evening", in the app's language. */
    public static String window(Context c, int minutes) {
        int end = (minutes + WINDOW_MINUTES) % (24 * 60);
        return c.getString(partOfDay(minutes), hhmm(minutes), hhmm(end));
    }

    public static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        long at = nextTrigger(minutes(c));
        try {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(c));
        } catch (SecurityException e) {
            try { am.set(AlarmManager.RTC_WAKEUP, at, pending(c)); } catch (Exception ignored) { }
        } catch (Exception ignored) { }
    }

    public static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        try { am.cancel(pending(c)); } catch (Exception ignored) { }
    }

    public static long nextTrigger(int minutes) {
        Calendar cal = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.set(Calendar.HOUR_OF_DAY, (minutes / 60) % 24);
        target.set(Calendar.MINUTE, minutes % 60);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);
        if (!target.after(cal)) target.add(Calendar.DAY_OF_MONTH, 1);
        return target.getTimeInMillis();
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.setAction(ACTION);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (android.os.Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c, REQ, i, flags);
    }
}
