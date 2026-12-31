package com.afsal.numberseries;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public class MainActivity extends BaseActivity {

    private static final int[] MENU_IDS = {R.id.btnTestSeries, R.id.btnPracticeMode};

    private boolean ready = false;

    private void setMenuEnabled(boolean on) {
        for (int i = 0; i < MENU_IDS.length; i++) {
            View v = findViewById(MENU_IDS[i]);
            if (v != null) v.setEnabled(on);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        applyScale();
        setMenuEnabled(false);

        Bank.load(this, new Runnable() {
            @Override public void run() {
                TextView loading = (TextView) findViewById(R.id.loading);
                ready = Bank.isLoaded();
                if (ready) {
                    if (loading != null) loading.setVisibility(View.GONE);
                    setMenuEnabled(true);
                } else if (loading != null) {
                    loading.setText(R.string.load_failed);
                    loading.setContentDescription(getString(R.string.load_failed));
                }
            }
        });

        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.btnTestSeries).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TestStartActivity.class));
            }
        });
        findViewById(R.id.btnPracticeMode).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, PracticeStartActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
