package com.afsal.numberseries;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;

import java.util.Locale;

/**
 * The one time setup screen on first open: what the reminder is for, what it needs on this
 * phone, and two ways out, allow or continue without. Nothing here is a wall: Continue
 * without reminders is always there and the screen can be left with the back key.
 */
public class SetupActivity extends BaseActivity {

    private static final int REQ_NOTIFICATIONS = 91;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        Panel.heading(this, container, getString(R.string.setup_title));
        Panel.body(this, container, getString(R.string.setup_intro));
        Panel.body(this, container, getString(R.string.setup_why));
        Panel.label(this, container, getString(R.string.setup_how));
        Panel.body(this, container, getString(makerText()));
        Panel.body(this, container, getString(R.string.setup_general));

        Panel.button(this, container, getString(R.string.setup_allow), true, new View.OnClickListener() {
            @Override public void onClick(View v) { allow(); }
        });
        Panel.button(this, container, getString(R.string.setup_battery_button), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openBattery(); }
        });
        Panel.button(this, container, getString(R.string.setup_skip), false, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Reminder.setOn(SetupActivity.this, false);
                finish();
            }
        });
        applyScale();
    }

    /** The instructions that match this phone's maker. */
    private int makerText() {
        String m = (Build.MANUFACTURER + " " + Build.BRAND).toLowerCase(Locale.US);
        if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco")) return R.string.setup_maker_xiaomi;
        if (m.contains("realme")) return R.string.setup_maker_realme;
        if (m.contains("oppo")) return R.string.setup_maker_oppo;
        if (m.contains("vivo") || m.contains("iqoo")) return R.string.setup_maker_vivo;
        if (m.contains("samsung")) return R.string.setup_maker_samsung;
        if (m.contains("oneplus")) return R.string.setup_maker_oneplus;
        return R.string.setup_maker_stock;
    }

    private void allow() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATIONS);
            return;
        }
        Reminder.setOn(this, true);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code != REQ_NOTIFICATIONS) return;
        boolean granted = results != null && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED;
        Reminder.setOn(this, granted);
        finish();
    }

    private void openBattery() {
        try {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (Exception e) {
            try {
                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception ignored) { }
        }
    }

    @Override
    public void onBackPressed() {
        // leaving without choosing is the same as continuing without reminders
        Reminder.setOn(this, Reminder.on(this));
        super.onBackPressed();
    }
}
