package com.afsal.numberseries;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

/** Builds the grouped settings panels used by Settings and the test start screen. */
public class Panel {
    public interface OnInt { void on(int value); }

    private static final int BASE_ID = 2000;

    public static TextView heading(Context c, LinearLayout parent, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(c.getResources().getColor(R.color.brand_dark));
        t.setPadding(0, Ui.dp(c, 24), 0, Ui.dp(c, 6));
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        parent.addView(t, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return t;
    }

    public static TextView label(Context c, LinearLayout parent, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(c.getResources().getColor(R.color.text_soft));
        t.setPadding(0, Ui.dp(c, 14), 0, Ui.dp(c, 2));
        parent.addView(t, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return t;
    }

    public static TextView body(Context c, LinearLayout parent, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        t.setTextColor(c.getResources().getColor(R.color.text_soft));
        t.setLineSpacing(Ui.dp(c, 3), 1f);
        t.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 4));
        parent.addView(t, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return t;
    }

    public static Button button(Context c, LinearLayout parent, String text, boolean primary, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, primary ? 20 : 18);
        b.setMinHeight(Ui.dp(c, 56));
        b.setMinimumHeight(Ui.dp(c, 56));
        b.setPadding(Ui.dp(c, 16), Ui.dp(c, 12), Ui.dp(c, 16), Ui.dp(c, 12));
        if (primary) {
            b.setBackgroundResource(R.drawable.btn_primary);
            b.setTextColor(0xFFFFFFFF);
        } else {
            b.setBackgroundResource(R.drawable.btn_secondary);
            b.setTextColor(c.getResources().getColor(R.color.secondary_text));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 12);
        b.setLayoutParams(lp);
        if (l != null) b.setOnClickListener(l);
        parent.addView(b);
        return b;
    }

    /**
     * A settings row that is announced as a plain item, without the word "button".
     * It stays clickable and focusable, so TalkBack still says "double tap to activate".
     */
    public static Button rowNoRole(Context c, LinearLayout parent, String text, View.OnClickListener l) {
        Button b = button(c, parent, text, true, l);
        b.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v,
                    android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(v, info);
                info.setClassName("android.widget.TextView");
            }
        });
        return b;
    }

    public static android.widget.CheckBox check(Context c, LinearLayout parent, String text,
                                                boolean checked, final OnInt cb) {
        android.widget.CheckBox box = new android.widget.CheckBox(c);
        box.setText(text);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        box.setTextColor(c.getResources().getColor(R.color.text));
        box.setChecked(checked);
        box.setMinHeight(Ui.dp(c, 56));
        box.setMinimumHeight(Ui.dp(c, 56));
        box.setPadding(Ui.dp(c, 4), Ui.dp(c, 12), Ui.dp(c, 4), Ui.dp(c, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 8);
        box.setLayoutParams(lp);
        box.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton b, boolean isChecked) {
                cb.on(isChecked ? 1 : 0);
            }
        });
        parent.addView(box);
        return box;
    }

    public static RadioGroup choices(Context c, LinearLayout parent, String[] labels, int[] values,
                                     int selected, final OnInt cb) {
        RadioGroup g = new RadioGroup(c);
        g.setOrientation(RadioGroup.VERTICAL);
        g.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < labels.length; i++) {
            RadioButton rb = new RadioButton(c);
            rb.setId(BASE_ID + i);
            rb.setText(labels[i]);
            rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            rb.setTextColor(c.getResources().getColor(R.color.text));
            rb.setMinHeight(Ui.dp(c, 52));
            rb.setMinimumHeight(Ui.dp(c, 52));
            rb.setPadding(Ui.dp(c, 4), Ui.dp(c, 10), Ui.dp(c, 4), Ui.dp(c, 10));
            g.addView(rb);
        }
        for (int i = 0; i < values.length && i < labels.length; i++) {
            if (values[i] == selected) {
                g.check(BASE_ID + i);
                break;
            }
        }
        g.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(RadioGroup group, int checkedId) {
                int pos = checkedId - BASE_ID;
                if (pos >= 0 && pos < values.length) cb.on(values[pos]);
            }
        });
        parent.addView(g);
        return g;
    }
}
