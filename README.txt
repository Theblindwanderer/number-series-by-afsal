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

Languages: English, Malayalam, Hindi, Tamil are complete. Kannada is listed in the
language picker; add res/values-kn/strings.xml and assets/questions_kn.json to fill it in.

See the handover note and the blueprint that came with this release for versions,
changes, the full build and signing steps, and the design rules.

Layout:
    AndroidManifest.xml        package, version code and name, screens
    build.sh                   aapt2 -> javac -> d8 -> zipalign -> apksigner
    check-bank.py              structural check for a question bank
    res/values/strings.xml     English interface
    res/values-ml|hi|ta/       Malayalam, Hindi, Tamil interface
    res/layout, res/drawable, res/raw   screens, shapes, the thirteen sounds
    assets/questions_*.json    the question banks, 2000 questions each
    java/com/afsal/numberseries/        the app code
