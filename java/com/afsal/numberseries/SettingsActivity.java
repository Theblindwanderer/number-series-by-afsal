package com.afsal.numberseries;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** Settings: a short introduction, then the list of choices, each on its own screen. */
public class SettingsActivity extends BaseActivity {

    private static final int[] SECTIONS = {
            SettingsSectionActivity.LANG, SettingsSectionActivity.TEST, SettingsSectionActivity.PRACTICE,
            SettingsSectionActivity.SOUND, SettingsSectionActivity.ACCESS
    };

    private static final int[] TITLES = {
            R.string.sec_language, R.string.sec_test, R.string.sec_practice,
            R.string.sec_sound, R.string.sec_accessibility
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        Panel.heading(this, container, getString(R.string.menu_settings));
        Panel.body(this, container, getString(R.string.settings_intro));

        for (int i = 0; i < SECTIONS.length; i++) {
            final int section = SECTIONS[i];
            Panel.rowNoRole(this, container, getString(TITLES[i]), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent it = new Intent(SettingsActivity.this, SettingsSectionActivity.class);
                    it.putExtra(SettingsSectionActivity.EXTRA_SECTION, section);
                    startActivity(it);
                }
            });
        }

        Panel.button(this, container, getString(R.string.sec_history), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, HistoryActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.sec_daily), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent it = new Intent(SettingsActivity.this, SettingsSectionActivity.class);
                it.putExtra(SettingsSectionActivity.EXTRA_SECTION, SettingsSectionActivity.DAILY);
                startActivity(it);
            }
        });
        Panel.button(this, container, getString(R.string.sec_battery), true, new View.OnClickListener() {
            @Override public void onClick(View v) { openBattery(); }
        });
        Panel.button(this, container, getString(R.string.sec_how_to_use), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, HowToActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.sec_about_app), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, AboutActivity.class));
            }
        });
        Panel.button(this, container, getString(R.string.sec_feedback), true, new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, FeedbackActivity.class));
            }
        });

        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        applyScale();
    }

    private void openBattery() {
        try {
            startActivity(new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        } catch (Exception e) {
            try {
                Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception ignored) {
                android.widget.Toast.makeText(this, R.string.battery_no_settings,
                        android.widget.Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
