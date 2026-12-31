package com.afsal.numberseries;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Fires once a day, posts the reminder, then sets tomorrow's alarm. */
public class AlarmReceiver extends BroadcastReceiver {

    public static final String CHANNEL = "daily_test";

    @Override
    public void onReceive(Context c, Intent intent) {
        if (!Reminder.on(c)) return;
        notify(c);
        Reminder.schedule(c);
    }

    private void notify(Context c) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL,
                    c.getString(R.string.daily_title), NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription(c.getString(R.string.daily_switch_hint));
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(c, MainActivity.class);
        open.putExtra("daily", true);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(c, 4712, open, flags);

        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(c, CHANNEL);
        } else {
            b = new Notification.Builder(c);
        }
        b.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(c.getString(R.string.daily_notif_title))
                .setContentText(c.getString(R.string.daily_notif_text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        try {
            nm.notify(4713, b.build());
        } catch (SecurityException ignored) {
            // notifications not allowed: nothing to do, and nothing to nag him about
        } catch (Exception ignored) { }
    }
}
