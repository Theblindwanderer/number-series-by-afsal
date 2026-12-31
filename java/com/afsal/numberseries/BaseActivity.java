package com.afsal.numberseries;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

public abstract class BaseActivity extends Activity {
    protected Prefs prefs;
    private String langAtCreate = "en";

    @Override
    protected void attachBaseContext(Context base) {
        langAtCreate = Lang.currentCode(base);
        super.attachBaseContext(Lang.wrap(base));
    }

    /**
     * A language picked in settings must show up everywhere straight away, including on
     * screens that are already in the back stack. Each screen rebuilds itself in the new
     * language the moment it comes back to the front.
     */
    protected boolean recreateIfLanguageChanged() {
        if (prefs == null) return false;
        String now = Lang.currentCode(this);
        if (!now.equals(langAtCreate)) {
            langAtCreate = now;
            recreate();
            return true;
        }
        return false;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
    }

    /** Grows every label by the user's text size setting. Call once after the layout is built. */
    protected void applyScale() {
        View root = findViewById(android.R.id.content);
        Ui.scaleText(root, prefs.textScale());
    }

    /** Speaks a short message through a live line on screen. */
    protected void say(TextView v, String msg) {
        if (v == null) return;
        v.setText(msg);
        v.announceForAccessibility(msg);
    }
}
