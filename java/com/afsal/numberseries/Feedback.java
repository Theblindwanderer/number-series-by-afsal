package com.afsal.numberseries;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

/** The two feedback routes: email compose and WhatsApp chat. */
public class Feedback {

    private static final String EMAIL = "achuafsal1994@gmail.com";
    private static final String WHATSAPP = "https://wa.me/919747034311";

    public static void attach(final Context c, LinearLayout parent) {
        Panel.button(c, parent, c.getString(R.string.feedback_email), true, new View.OnClickListener() {
            @Override public void onClick(View v) { email(c); }
        });
        Panel.button(c, parent, c.getString(R.string.feedback_whatsapp), true, new View.OnClickListener() {
            @Override public void onClick(View v) { whatsapp(c); }
        });
    }

    public static void email(Context c) {
        try {
            Intent i = new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("mailto:" + EMAIL));
            i.putExtra(Intent.EXTRA_SUBJECT, c.getString(R.string.feedback_subject));
            i.putExtra(Intent.EXTRA_TEXT, "");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(c, R.string.no_email_app, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(c, R.string.no_email_app, Toast.LENGTH_LONG).show();
        }
    }

    public static void whatsapp(Context c) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(c, R.string.no_whatsapp, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(c, R.string.no_whatsapp, Toast.LENGTH_LONG).show();
        }
    }
}
