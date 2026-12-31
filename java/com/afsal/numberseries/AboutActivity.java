package com.afsal.numberseries;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);

        Panel.heading(this, container, getString(R.string.app_name));
        Panel.body(this, container, About.text(this));
        Panel.body(this, container,
                getString(R.string.about_version, About.version(this), About.versionCode(this)));
        Panel.button(this, container, getString(R.string.back_to_settings), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        applyScale();
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateIfLanguageChanged();
    }
}
