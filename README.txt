Number Series by Afsal - source tree
====================================
Package: com.afsal.numberseries
Release: 1.16 (versionCode 18)

This folder is the complete source of one release. It builds an APK with build.sh;
there is no Gradle and no AndroidX, only the Android SDK build tools.

What is NOT in this folder: keystore.jks and ks.pass. They live in the separate
signing folder and must never be put in a public repository. To build a signed APK,
copy both of them into this folder first (build.sh reads them from here).

Build:
    SDK=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 ./build.sh

Languages: English, Malayalam, Hindi, Tamil and Kannada, complete for the interface
and the questions, 2000 questions each. The launcher label is app_label, English only.

The app declares four permissions: VIBRATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED
and REQUEST_IGNORE_BATTERY_OPTIMIZATIONS. Only the notification permission is a runtime
permission; it is asked for only when the user chooses to allow the daily reminder. The
boot permission is there so the daily alarm is set again after a restart or an update
(BootReceiver). The battery permission is there so the battery row can open this app's
own battery optimisation page (Battery.java), with the system list as the fallback.

See the handover note and the blueprint that came with this release.

Layout:
    AndroidManifest.xml        package, version code and name, screens, the two receivers
    build.sh                   aapt2 -> javac -> d8 -> zipalign -> apksigner
    check-bank.py              structural check for a question bank
    res/values/strings.xml     English interface
    res/values-ml|hi|ta|kn/    the four translations
    res/layout, res/drawable, res/raw   screens, shapes, the thirteen sounds
    assets/questions_*.json    the five question banks, 2000 questions each
    java/com/afsal/numberseries/        the app code, 39 files
