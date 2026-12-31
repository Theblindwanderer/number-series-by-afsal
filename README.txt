Number Series by Afsal - source tree
====================================
Package: com.afsal.numberseries

This folder is the complete source of one release. It builds an APK with build.sh;
there is no Gradle and no AndroidX, only the Android SDK build tools.

What is NOT in this folder: keystore.jks and ks.pass. They live in the separate
signing folder and must never be put in a public repository. To build a signed APK,
copy both of them into this folder first (build.sh reads them from here).

Build:
    SDK=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 ./build.sh

Languages: English, Malayalam, Hindi, Tamil and Kannada, complete for the interface
(res/values*) and the questions (assets/questions_*.json), 2000 questions each.
The launcher label is app_label, English only and never translated, so the app keeps
its place in the app drawer. app_name is the translated name used on the screens.

See the handover note and the blueprint that came with this release for versions,
changes, the full build and signing steps, and the design rules.

Layout:
    AndroidManifest.xml        package, version code and name, screens
    build.sh                   aapt2 -> javac -> d8 -> zipalign -> apksigner
    check-bank.py              structural check for a question bank
    res/values/strings.xml     English interface
    res/values-ml|hi|ta|kn/    the four translations
    res/layout, res/drawable, res/raw   screens, shapes, the thirteen sounds
    assets/questions_*.json    the five question banks, 2000 questions each
    java/com/afsal/numberseries/        the app code
