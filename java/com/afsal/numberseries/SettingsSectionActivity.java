package com.afsal.numberseries;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** One settings category on its own screen, reached from the settings list. */
public class SettingsSectionActivity extends BaseActivity {

    public static final String EXTRA_SECTION = "section";

    public static final int LANG = 0;
    public static final int TEST = 1;
    public static final int PRACTICE = 2;
    public static final int SOUND = 3;
    public static final int ACCESS = 4;
    public static final int FEEDBACK = 5;
    public static final int DAILY = 6;

    private static final String[] LANG_CODES = {"en", "ml", "hi", "ta", "kn"};
    private static final int[] COUNTS = {10, 20, 25, 30, 35, 40};
    private static final int[] RATES = {10, 15, 20, 25, 30};

    private LinearLayout container;
    private int section = TEST;
    private Sounds preview;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_panel);
        container = (LinearLayout) findViewById(R.id.container);
        section = getIntent().getIntExtra(EXTRA_SECTION, TEST);
        build();
        applyScale();
    }

    private void build() {
        container.removeAllViews();
        Panel.heading(this, container, getString(titleRes()));

        switch (section) {
            case LANG: buildLanguage(); break;
            case TEST: buildTest(); break;
            case PRACTICE: buildPractice(); break;
            case SOUND: buildSound(); break;
            case ACCESS: buildAccess(); break;
            case FEEDBACK: buildFeedback(); break;
            case DAILY: buildDaily(); break;
            default: buildFeedback(); break;
        }

        Panel.button(this, container, getString(R.string.back_to_settings), false, new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
    }

    private int titleRes() {
        switch (section) {
            case LANG: return R.string.sec_language;
            case TEST: return R.string.sec_test;
            case PRACTICE: return R.string.sec_practice;
            case SOUND: return R.string.sec_sound;
            case ACCESS: return R.string.sec_accessibility;
            case DAILY: return R.string.daily_title;
            default: return R.string.sec_feedback;
        }
    }

    private void buildLanguage() {
        Panel.choices(this, container,
                new String[]{getString(R.string.lang_english), getString(R.string.lang_malayalam),
                        getString(R.string.lang_hindi), getString(R.string.lang_tamil),
                        getString(R.string.lang_kannada)},
                new int[]{0, 1, 2, 3, 4}, langIndex(), new Panel.OnInt() {
                    @Override public void on(int value) { setLanguage(LANG_CODES[value]); }
                });
    }

    private void buildTest() {
        Panel.body(this, container, getString(R.string.test_settings_note));
        Panel.label(this, container, getString(R.string.questions_in_level));
        Panel.choices(this, container, new String[]{
                getString(R.string.count_10), getString(R.string.count_20), getString(R.string.count_25),
                getString(R.string.count_30), getString(R.string.count_35), getString(R.string.count_40)
        }, COUNTS, prefs.count(), new Panel.OnInt() {
            @Override public void on(int value) { prefs.setCount(value); }
        });
        Panel.label(this, container, getString(R.string.time_per_question));
        Panel.choices(this, container, new String[]{
                getString(R.string.rate_1), getString(R.string.rate_15), getString(R.string.rate_2),
                getString(R.string.rate_25), getString(R.string.rate_3)
        }, RATES, prefs.rate(), new Panel.OnInt() {
            @Override public void on(int value) { prefs.setRate(value); }
        });
        Panel.label(this, container, getString(R.string.timer_label));
        Panel.choices(this, container,
                new String[]{getString(R.string.on), getString(R.string.off)},
                new int[]{1, 0}, prefs.timer() ? 1 : 0, new Panel.OnInt() {
                    @Override public void on(int value) { prefs.setTimer(value == 1); }
                });
        Panel.label(this, container, getString(R.string.question_order));
        Panel.body(this, container, getString(R.string.order_hint));
        Panel.choices(this, container, Orders.labels(this), new int[]{0, 1, 2, 3, 4, 5},
                prefs.testOrder(), new Panel.OnInt() {
                    @Override public void on(int value) { prefs.setTestOrder(value); }
                });
    }

    private void buildPractice() {
        Panel.label(this, container, getString(R.string.question_order));
        Panel.choices(this, container, Orders.practiceLabels(this), new int[]{0, 1, 2, 3, 4, 5},
                prefs.practiceOrder(), new Panel.OnInt() {
                    @Override public void on(int value) { prefs.setPracticeOrder(value); }
                });
        Panel.label(this, container, getString(R.string.start_practice_questions));
        Panel.choices(this, container, new String[]{
                getString(R.string.count_10), getString(R.string.count_20), getString(R.string.count_25),
                getString(R.string.count_30), getString(R.string.count_35), getString(R.string.count_40)
        }, COUNTS, prefs.practiceCount(), new Panel.OnInt() {
            @Override public void on(int value) { prefs.setPracticeCount(value); }
        });
    }

    private void buildSound() {
        Panel.body(this, container, getString(R.string.sound_master_hint));
        Panel.check(this, container, getString(R.string.sound_master), prefs.feedbackOn(), new Panel.OnInt() {
            @Override public void on(int value) { prefs.setFeedbackOn(value == 1); }
        });

        Panel.label(this, container, getString(R.string.correct_sound));
        Panel.choices(this, container, new String[]{
                getString(R.string.sound_off), getString(R.string.sound_chime), getString(R.string.sound_applause),
                getString(R.string.sound_sparkle), getString(R.string.sound_bell), getString(R.string.sound_fanfare)
        }, new int[]{0, 1, 2, 3, 4, 5}, prefs.correctSound(), new Panel.OnInt() {
            @Override public void on(int value) {
                prefs.setCorrectSound(value);
                if (preview != null) preview.previewCorrect(value);
            }
        });

        Panel.label(this, container, getString(R.string.wrong_sound));
        Panel.choices(this, container, new String[]{
                getString(R.string.sound_off), getString(R.string.sound_buzz), getString(R.string.sound_thud),
                getString(R.string.sound_descend), getString(R.string.sound_click), getString(R.string.sound_womp)
        }, new int[]{0, 1, 2, 3, 4, 5}, prefs.wrongSound(), new Panel.OnInt() {
            @Override public void on(int value) {
                prefs.setWrongSound(value);
                if (preview != null) preview.previewWrong(value);
            }
        });

        Panel.label(this, container, getString(R.string.timer_sound));
        Panel.choices(this, container, new String[]{
                getString(R.string.sound_off), getString(R.string.sound_beep),
                getString(R.string.sound_tick), getString(R.string.sound_chime)
        }, new int[]{0, 1, 2, 3}, prefs.timerSound(), new Panel.OnInt() {
            @Override public void on(int value) {
                prefs.setTimerSound(value);
                if (preview != null) preview.previewTimer(value);
            }
        });
    }

    private void buildAccess() {
        Panel.label(this, container, getString(R.string.text_size));
        Panel.choices(this, container, new String[]{
                getString(R.string.text_normal), getString(R.string.text_large), getString(R.string.text_xlarge)
        }, new int[]{0, 1, 2}, prefs.textSize(), new Panel.OnInt() {
            @Override public void on(int value) {
                prefs.setTextSize(value);
                recreate();
            }
        });
    }

    private void buildDaily() {
        Panel.body(this, container, getString(R.string.daily_switch_hint));

        Panel.check(this, container, getString(R.string.daily_switch), Reminder.on(this), new Panel.OnInt() {
            @Override public void on(int value) {
                boolean want = value == 1;
                if (want && !notificationsAllowed()) {
                    askForNotifications();
                    return;
                }
                Reminder.setOn(SettingsSectionActivity.this, want);
                build();
            }
        });

        Panel.label(this, container, getString(R.string.daily_time_label));
        Panel.body(this, container, Reminder.hhmm(Reminder.minutes(this)));
        Panel.body(this, container, getString(R.string.daily_window_line,
                Reminder.window(this, Reminder.minutes(this))));
        Panel.button(this, container, getString(R.string.change_time), false, new View.OnClickListener() {
            @Override public void onClick(View v) { pickTime(); }
        });

        // the note is only true once the weak share has actually started
        if (Reminder.on(this) && DailyTest.weakSlots(prefs.dailyCompleted(),
                DailyTest.attempts(History.load(this))) > 0) {
            Panel.body(this, container, getString(R.string.daily_weak_note));
        }
        if (!notificationsAllowed()) {
            Panel.body(this, container, getString(R.string.daily_permission_needed));
        }
    }

    private void pickTime() {
        int minutes = Reminder.minutes(this);
        android.app.TimePickerDialog d = new android.app.TimePickerDialog(this,
                new android.app.TimePickerDialog.OnTimeSetListener() {
                    @Override public void onTimeSet(android.widget.TimePicker view, int hour, int minute) {
                        Reminder.setMinutes(SettingsSectionActivity.this, hour * 60 + minute);
                        build();
                    }
                }, (minutes / 60) % 24, minutes % 60, true);
        d.show();
    }

    private boolean notificationsAllowed() {
        try {
            android.app.NotificationManager nm =
                    (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            return nm != null && nm.areNotificationsEnabled();
        } catch (Exception e) {
            return true;
        }
    }

    private void askForNotifications() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 77);
        } else {
            // nothing to ask here: the system settings hold the switch
            Reminder.setOn(this, false);
            build();
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code != 77) return;
        boolean granted = results != null && results.length > 0
                && results[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;
        Reminder.setOn(this, granted);
        build();
    }

    private void buildFeedback() {
        Panel.body(this, container, getString(R.string.feedback_note));
        Feedback.attach(this, container);
    }

    private int langIndex() {
        String code = prefs.lang();
        for (int i = 0; i < LANG_CODES.length; i++) if (LANG_CODES[i].equals(code)) return i;
        return 0;
    }

    private void setLanguage(String code) {
        if (code.equals(prefs.lang())) return;
        prefs.setLang(code);
        if (!Lang.isTranslated(this, code)) {
            new AlertDialog.Builder(this)
                    .setMessage(R.string.lang_not_ready)
                    .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface d, int w) { recreate(); }
                    })
                    .show();
        } else {
            recreate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfLanguageChanged()) return;
        if (section == SOUND && preview == null) preview = new Sounds(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (preview != null) {
            preview.release();
            preview = null;
        }
    }
}
