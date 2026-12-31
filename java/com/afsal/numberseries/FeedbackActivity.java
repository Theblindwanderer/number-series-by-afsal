package com.afsal.numberseries;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

public class FeedbackActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        LinearLayout container = (LinearLayout) findViewById(R.id.container);
        Panel.heading(this, container, getString(R.string.menu_feedback));
        Panel.body(this, container, getString(R.string.feedback_note));
        Feedback.attach(this, container);
        Panel.button(this, container, getString(R.string.back_to_menu), false, new View.OnClickListener() {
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
